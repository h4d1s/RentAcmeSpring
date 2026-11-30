package com.pixellabs.payment.infrastructure.messaging.listeners;

import com.pixellabs.libs.eventbus.events.UserCreatedIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.payment.infrastructure.messaging.RabbitQueues;
import com.pixellabs.payment.infrastructure.payment.services.StripePaymentService;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserCreatedIntegrationEventListener {
    private final InboxEventRepository inboxEventRepository;
    private final ObjectMapper objectMapper;
    private final StripePaymentService paymentService;

    @Transactional
    @RabbitListener(
        queues = RabbitQueues.PAYMENT_SVC_USER_CREATED_QUEUE,
        containerFactory = "rawRabbitListenerContainerFactory"
    )
    public void handle(Message message)
        throws StripeException {
        MessageProperties props = message.getMessageProperties();
        String messageId = props.getMessageId();
        String eventType = props.getType();
        Object aggregateIdHeader = props.getHeaders().get("aggregateId");
        Object aggregateTypeHeader = props.getHeaders().get("aggregateType");
        String aggregateId = aggregateIdHeader != null ? aggregateIdHeader.toString() : null;
        String aggregateType = aggregateTypeHeader != null ? aggregateTypeHeader.toString() : null;
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        if (inboxEventRepository.existsByMessageId(messageId)) {
            return;
        }
        UserCreatedIntegrationEvent event = objectMapper.readValue(
            payload,
            UserCreatedIntegrationEvent.class
        );

        InboxEvent inboxEvent = new InboxEvent(
            messageId,
            aggregateType,
            aggregateId,
            eventType,
            payload
        );
        inboxEventRepository.save(inboxEvent);

        Customer customer = paymentService.createCustomer(
            event.id(),
            event.firstName(),
            event.lastName(),
            event.email());
        log.info("Created customer: {}", customer.getEmail());
    }
}
