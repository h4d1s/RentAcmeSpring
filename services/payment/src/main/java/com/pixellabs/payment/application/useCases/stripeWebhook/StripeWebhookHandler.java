package com.pixellabs.payment.application.useCases.stripeWebhook;

import com.pixellabs.libs.eventbus.events.PaymentIntentCanceledIntegrationEvent;
import com.pixellabs.libs.eventbus.events.PaymentIntentFailedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.PaymentIntentSucceededIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.libs.messaging.outbox.OutboxEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEventRepository;
import com.pixellabs.payment.application.exceptions.NotFoundException;
import com.pixellabs.payment.domain.exceptions.PaymentDomainException;
import com.pixellabs.payment.domain.paymentAggregate.Payment;
import com.pixellabs.payment.domain.paymentAggregate.PaymentRepository;
import com.pixellabs.payment.infrastructure.messaging.exceptions.InvalidStripeWebhookException;
import com.pixellabs.payment.infrastructure.payment.configs.StripeProperties;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.net.Webhook;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import tools.jackson.databind.ObjectMapper;

import java.util.Optional;
import java.util.UUID;

@Validated
@Service
@RequiredArgsConstructor
public class StripeWebhookHandler {
    private final StripeProperties stripeProperties;
    private final PaymentRepository paymentRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final InboxEventRepository inboxEventRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void handle(@Valid StripeWebhookCommand command)
        throws StripeException, PaymentDomainException {
        Event stripeEvent = Webhook.constructEvent(
            command.json(),
            command.stripeSignature(),
            stripeProperties.webhook().secret()
        );

        String stripeEventId = stripeEvent.getId();
        if (inboxEventRepository.existsByMessageId(stripeEventId)) {
            return;
        }

        switch (stripeEvent.getType()) {
            case "payment_intent.succeeded" -> handleSucceeded(stripeEvent, command.json());
            case "payment_intent.canceled" -> handleCanceled(stripeEvent, command.json());
            case "payment_intent.payment_failed" -> handleFailed(stripeEvent, command.json());
            default -> {
                // Unsupported events.
            }
        }
    }

    private void handleSucceeded(Event stripeEvent, String payload)
        throws PaymentDomainException {
        PaymentIntent paymentIntent = getPaymentIntent(stripeEvent);
        Payment payment = getPayment(paymentIntent);
        payment.markAsSucceeded();
        paymentRepository.save(payment);

        InboxEvent inbox = new InboxEvent(
            stripeEvent.getId(),
            payment.aggregateType(),
            payment.getId().toString(),
            stripeEvent.getType(),
            payload
        );
        inboxEventRepository.save(inbox);

        String correlationId = paymentIntent.getMetadata().get("correlateId");
        PaymentIntentSucceededIntegrationEvent event =
            new PaymentIntentSucceededIntegrationEvent(
                UUID.fromString(correlationId),
                payment.getBookingId(),
                payment.getUserId()
            );
        String serializedEvent = objectMapper.writeValueAsString(event);
        OutboxEvent outbox = new OutboxEvent(
            payment.aggregateType(),
            payment.getId().toString(),
            event.eventType(),
            serializedEvent
        );
        outboxEventRepository.save(outbox);
    }

    private void handleCanceled(Event stripeEvent, String payload)
        throws PaymentDomainException {
        PaymentIntent paymentIntent = getPaymentIntent(stripeEvent);
        Payment payment = getPayment(paymentIntent);
        payment.markAsCanceled();
        paymentRepository.save(payment);

        InboxEvent inbox = new InboxEvent(
            stripeEvent.getId(),
            payment.aggregateType(),
            payment.getId().toString(),
            stripeEvent.getType(),
            payload
        );
        inboxEventRepository.save(inbox);

        String correlationId = paymentIntent.getMetadata().get("correlateId");
        PaymentIntentCanceledIntegrationEvent event =
            new PaymentIntentCanceledIntegrationEvent(
                UUID.fromString(correlationId),
                payment.getBookingId(),
                payment.getId()
            );
        String serializedEvent = objectMapper.writeValueAsString(event);
        OutboxEvent outbox = new OutboxEvent(
            payment.aggregateType(),
            payment.getId().toString(),
            event.eventType(),
            serializedEvent
        );
        outboxEventRepository.save(outbox);
    }

    private void handleFailed(Event stripeEvent, String payload)
        throws PaymentDomainException {
        PaymentIntent paymentIntent = getPaymentIntent(stripeEvent);
        Payment payment = getPayment(paymentIntent);
        payment.markAsFailed();
        paymentRepository.save(payment);

        InboxEvent inbox = new InboxEvent(
            stripeEvent.getId(),
            payment.aggregateType(),
            payment.getId().toString(),
            stripeEvent.getType(),
            payload
        );
        inboxEventRepository.save(inbox);

        String correlationId = paymentIntent.getMetadata().get("correlateId");
        PaymentIntentFailedIntegrationEvent event =
            new PaymentIntentFailedIntegrationEvent(
                UUID.fromString(correlationId),
                payment.getBookingId(),
                payment.getUserId()
            );
        String serializedEvent = objectMapper.writeValueAsString(event);
        OutboxEvent outbox = new OutboxEvent(
            payment.aggregateType(),
            payment.getId().toString(),
            event.eventType(),
            serializedEvent
        );
        outboxEventRepository.save(outbox);
    }

    private PaymentIntent getPaymentIntent(Event event) {
        Optional<StripeObject> stripeObject =  event
            .getDataObjectDeserializer()
            .getObject();

        return stripeObject
            .filter(PaymentIntent.class::isInstance)
            .map(PaymentIntent.class::cast)
            .orElseThrow(() -> new InvalidStripeWebhookException(
                "Unable to deserialize Stripe event: " + event.getType()
            ));
    }

    private Payment getPayment(PaymentIntent paymentIntent) {
        return paymentRepository
            .findByStripePaymentIntentId(paymentIntent.getId())
            .orElseThrow(() -> new NotFoundException(
                "Payment not found: " + paymentIntent.getId()
            ));
    }
}
