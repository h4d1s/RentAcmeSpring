package com.pixellabs.user.infrastructure.messaging.listeners;

import com.pixellabs.libs.eventbus.events.KeycloakAdminIntegrationEvent;
import com.pixellabs.libs.eventbus.events.KeycloakClientIntegrationEvent;
import com.pixellabs.libs.eventbus.events.KeycloakUserRepresentation;
import com.pixellabs.libs.eventbus.events.UserCreatedIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.libs.messaging.outbox.OutboxEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEventRepository;
import com.pixellabs.user.application.exceptions.NotFoundException;
import com.pixellabs.user.domain.userAggregate.User;
import com.pixellabs.user.domain.userAggregate.UserRepository;
import com.pixellabs.user.domain.userAggregate.exceptions.UserDomainException;
import com.pixellabs.user.infrastructure.identity.KeycloakManagementService;
import com.pixellabs.user.infrastructure.messaging.RabbitQueues;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
@Component
public class KeycloakUserLifecycleEventListener {
    private final UserRepository userRepository;
    private final KeycloakManagementService keycloakManagementService;
    private final ObjectMapper objectMapper;
    private final InboxEventRepository inboxEventRepository;
    private final OutboxEventRepository outboxEventRepository;

    @Transactional
    @RabbitListener(
        queues = RabbitQueues.KEYCLOAK_CLIENT_EVENTS_QUEUE,
        containerFactory = "rawRabbitListenerContainerFactory"
    )
    public void handle(Message message)
        throws Exception {
        MessageProperties props = message.getMessageProperties();
        String messageId = props.getMessageId();
        String eventType = props.getType();
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        if(inboxEventRepository.existsByMessageId(messageId)) {
            return;
        }

        Optional<User> processedUser;
        JsonNode json = objectMapper.readTree(message.getBody());
        if (json.has("operationType")) {
            KeycloakAdminIntegrationEvent event = objectMapper.treeToValue(json, KeycloakAdminIntegrationEvent.class);
            processedUser = handleAdminEvent(event);
        } else if (json.has("type")) {
            KeycloakClientIntegrationEvent event = objectMapper.treeToValue(json, KeycloakClientIntegrationEvent.class);
            processedUser = handleClientEvent(event);
        } else {
            log.warn("Unknown Keycloak event: {}", json);
            return;
        }

        if (processedUser.isEmpty()) {
            log.info("Keycloak event ignored: {}", messageId);
            return;
        }

        User user = processedUser.get();
        saveInboxEvent(
            messageId,
            user.aggregateType(),
            user.getId().toString(),
            eventType,
            payload
        );
        saveOutboxEvent(user);
    }

    private void saveInboxEvent(
        String messageId,
        String aggregateType,
        String aggregateId,
        String eventType,
        String payload) {
        InboxEvent inboxEvent = new InboxEvent(
            messageId,
            aggregateType,
            aggregateId,
            eventType,
            payload
        );
        inboxEventRepository.save(inboxEvent);
    }

    private void saveOutboxEvent(User user) {
        UserCreatedIntegrationEvent event = new UserCreatedIntegrationEvent(
            UUID.randomUUID(),
            user.getId(),
            user.getEmail(),
            user.getFirstName(),
            user.getLastName());
        String serializedEvent = objectMapper.writeValueAsString(event);
        OutboxEvent outbox = new OutboxEvent(
            user.aggregateType(),
            user.getId().toString(),
            event.eventType(),
            serializedEvent
        );
        outboxEventRepository.save(outbox);
    }

    private Optional<User> handleClientEvent(KeycloakClientIntegrationEvent event)
        throws UserDomainException {
        if (event.type() == null ||
            event.userId() == null ||
            event.userId().isBlank()) {
            return Optional.empty();
        }

        if (event.representation() == null) {
            return Optional.empty();
        }
        KeycloakUserRepresentation userRepresentation =
            objectMapper.readValue(
                event.representation(),
                KeycloakUserRepresentation.class
            );

        switch (event.type()) {
            case "REGISTER" -> {
                User user = createUser(event.userId(), userRepresentation);
                return Optional.of(user);
            }
            default -> {
                log.info("Unsupported client event: {}", event.type());
                return Optional.empty();
            }
        }
    }

    public Optional<User> handleAdminEvent(KeycloakAdminIntegrationEvent event)
        throws UserDomainException {
        if (!"USER".equals(event.resourceType())) {
            return Optional.empty();
        }

        String resourcePath = event.resourcePath();
        if (resourcePath == null || !resourcePath.startsWith("users/")) {
            log.warn("Invalid Keycloak resource path: {}", resourcePath);
            return Optional.empty();
        }

        String userId = resourcePath.substring("users/".length());
        if (userId.isBlank()) {
            return Optional.empty();
        }

        if (event.representation() == null) {
            return Optional.empty();
        }
        KeycloakUserRepresentation userRepresentation =
            objectMapper.readValue(
                event.representation(),
                KeycloakUserRepresentation.class
            );

        switch (event.operationType()) {
            case "CREATE" -> {
                User user = createUser(userId, userRepresentation);
                return Optional.of(user);
            }
            case "UPDATE" -> {
                User user = updateUser(userId, userRepresentation);
                return Optional.of(user);
            }
            case "DELETE" -> {
                User user = deleteUser(userId);
                return Optional.of(user);
            }
            default -> {
                log.info(
                    "Unsupported Keycloak admin operation: {}",
                    event.operationType()
                );
                return Optional.empty();
            }
        }
    }

    private User createUser(
        String userId,
        KeycloakUserRepresentation userRepresentation) throws UserDomainException {
        User newUser = new User(
            userId,
            userRepresentation.username(),
            userRepresentation.email(),
            userRepresentation.firstName(),
            userRepresentation.lastName(),
            ""
        );
        return userRepository.save(newUser);
    }

    private User updateUser(
        String userId,
        KeycloakUserRepresentation userRepresentation) throws UserDomainException {
        User user = userRepository
            .findByExternalId(userId)
            .orElseThrow(() -> new NotFoundException("User not found."));
        user.updateEmail(userRepresentation.email());
        user.updateUsername(userRepresentation.username());
        user.updateFirstName(userRepresentation.firstName());
        user.updateLastName(userRepresentation.lastName());
        return userRepository.save(user);
    }

    private User deleteUser(String userId) {
        User user = userRepository
            .findByExternalId(userId)
            .orElseThrow(() -> new NotFoundException("User not found."));
        userRepository.delete(user);
        keycloakManagementService.deleteUserById(userId);
        return user;
    }
}
