package com.pixellabs.payment.infrastructure.messaging.listeners;

import com.pixellabs.libs.eventbus.commands.CreatePaymentIntentCommand;
import com.pixellabs.libs.eventbus.events.PaymentIntentCreatedIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.libs.messaging.outbox.OutboxEvent;
import com.pixellabs.libs.messaging.outbox.OutboxEventRepository;
import com.pixellabs.libs.user.grpc.UserGrpcClientService;
import com.pixellabs.libs.user.grpc.models.UserResponse;
import com.pixellabs.payment.domain.exceptions.PaymentDomainException;
import com.pixellabs.payment.domain.paymentAggregate.Payment;
import com.pixellabs.payment.domain.paymentAggregate.PaymentRepository;
import com.pixellabs.payment.infrastructure.messaging.RabbitQueues;
import com.pixellabs.payment.infrastructure.messaging.exceptions.CustomerNotFoundException;
import com.pixellabs.payment.infrastructure.payment.services.StripePaymentService;
import com.stripe.exception.StripeException;
import com.stripe.model.Customer;
import com.stripe.model.PaymentIntent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class CreatePaymentIntentCommandListener {
	private final InboxEventRepository inboxEventRepository;
	private final StripePaymentService stripePaymentService;
	private final UserGrpcClientService userGrpcClientService;
	private final PaymentRepository paymentRepository;
	private final ObjectMapper objectMapper;
	private final OutboxEventRepository outboxEventRepository;

	@Transactional
	@RabbitListener(
		queues = RabbitQueues.PAYMENT_SVC_PAYMENT_CREATE_INTENT_COMMAND_QUEUE,
		containerFactory = "rawRabbitListenerContainerFactory"
	)
	public void handle(Message message)
		throws PaymentDomainException, StripeException {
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
		CreatePaymentIntentCommand command = objectMapper.readValue(
			payload,
			CreatePaymentIntentCommand.class
		);

		InboxEvent inboxEvent = new InboxEvent(
			messageId,
			aggregateType,
			aggregateId,
			eventType,
			payload
		);
		inboxEventRepository.save(inboxEvent);

		UserResponse user = userGrpcClientService.getUser(command.userId());
		Customer customer = stripePaymentService.getCustomerByEmail(user.email())
			.orElseThrow(() -> new CustomerNotFoundException("Customer not found."));
		PaymentIntent paymentIntent = stripePaymentService.createIntent(
			command.correlateId(),
			command.bookingId(),
			user.id(),
			command.totalPrice(),
			customer.getId()
		);
		Payment payment = new Payment(
			command.bookingId(),
			command.userId(),
			paymentIntent.getId(),
			paymentIntent.getAmount(),
			paymentIntent.getCurrency());
		paymentRepository.save(payment);

		PaymentIntentCreatedIntegrationEvent event = new PaymentIntentCreatedIntegrationEvent(
			command.correlateId(),
			payment.getBookingId(),
			payment.getUserId(),
			payment.getStripePaymentIntentId()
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
}
