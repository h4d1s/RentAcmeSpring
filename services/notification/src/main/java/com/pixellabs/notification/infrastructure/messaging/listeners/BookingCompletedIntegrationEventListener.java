package com.pixellabs.notification.infrastructure.messaging.listeners;

import com.pixellabs.libs.eventbus.events.BookingCompletedIntegrationEvent;
import com.pixellabs.libs.messaging.inbox.InboxEvent;
import com.pixellabs.libs.messaging.inbox.InboxEventRepository;
import com.pixellabs.libs.reservation.grpc.GetBookingResponse;
import com.pixellabs.libs.reservation.grpc.ReservationGrpcClientService;
import com.pixellabs.libs.user.grpc.UserGrpcClientService;
import com.pixellabs.libs.user.grpc.models.UserResponse;
import com.pixellabs.notification.infrastructure.messaging.RabbitQueues;
import com.pixellabs.notification.infrastructure.services.EmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class BookingCompletedIntegrationEventListener {
	private final EmailService emailService;
	private final ReservationGrpcClientService bookingService;
	private final UserGrpcClientService userService;
	private final InboxEventRepository inboxEventRepository;
	private final ObjectMapper objectMapper;

	@Transactional
	@RabbitListener(
		queues = RabbitQueues.NOTIFICATION_BOOKING_COMPLETED_QUEUE,
		containerFactory = "rawRabbitListenerContainerFactory"
	)
	public void handle(Message message) {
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
		BookingCompletedIntegrationEvent event = objectMapper.readValue(
			payload,
			BookingCompletedIntegrationEvent.class
		);
		InboxEvent inboxEvent = new InboxEvent(
			messageId,
			aggregateType,
			aggregateId,
			eventType,
			payload
		);
		inboxEventRepository.save(inboxEvent);

		GetBookingResponse bookingResponse = bookingService
			.getBooking(event.bookingId());
		UserResponse userResponse = userService
			.getUser(UUID.fromString(bookingResponse.getUserId()));
		emailService.send(
			userResponse.email(),
			"Booking completed",
			"Booking successfully completed.");
    }
}
