package com.pixellabs.reservation.infrastructure.messaging.listeners;

import com.pixellabs.libs.eventbus.events.PaymentIntentSucceededIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.reservation.domain.exceptions.ReservationDomainException;
import com.pixellabs.reservation.infrastructure.messaging.RabbitQueues;
import com.pixellabs.reservation.infrastructure.orchestration.BookingSagaWorkflow;
import com.pixellabs.reservation.infrastructure.orchestration.models.WorkflowConstants;
import io.temporal.client.WorkflowClient;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class PaymentIntentSucceededIntegrationEventListener {
    private final WorkflowClient workflowClient;
    private final InboxEventRepository inboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    @RabbitListener(
        queues = RabbitQueues.RESERVATION_PAYMENT_INTENT_SUCCEEDED_QUEUE,
        containerFactory = "rawRabbitListenerContainerFactory"
    )
    public void handle(Message message)
        throws ReservationDomainException {
        MessageProperties props = message.getMessageProperties();
        String messageId = props.getMessageId();
        String eventType = props.getType();
        Object aggregateIdHeader = props.getHeaders().get("aggregateId");
        Object aggregateTypeHeader = props.getHeaders().get("aggregateType");
        String aggregateId = aggregateIdHeader != null ? aggregateIdHeader.toString() : null;
        String aggregateType = aggregateTypeHeader != null ? aggregateTypeHeader.toString() : null;
        String payload = new String(message.getBody(), StandardCharsets.UTF_8);

        if(inboxEventRepository.existsByMessageId(messageId)) {
            return;
        }
        PaymentIntentSucceededIntegrationEvent event = objectMapper.readValue(
            payload,
            PaymentIntentSucceededIntegrationEvent.class
        );
        InboxEvent inboxEvent = new InboxEvent(
            messageId,
            aggregateType,
            aggregateId,
            eventType,
            payload
        );
        inboxEventRepository.save(inboxEvent);

        String workflowId = WorkflowConstants.BOOKING_WORKFLOW_ID_PREFIX + event.correlateId();
        BookingSagaWorkflow workflow =
            workflowClient.newWorkflowStub(
                BookingSagaWorkflow.class,
                workflowId
            );
        workflow.onPaymentIntentSucceeded(event);
    }
}
