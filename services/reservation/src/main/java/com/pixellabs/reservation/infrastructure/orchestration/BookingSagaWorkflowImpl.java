package com.pixellabs.reservation.infrastructure.orchestration;

import com.pixellabs.libs.eventbus.commands.ConfirmBookingIntegrationCommand;
import com.pixellabs.libs.eventbus.commands.CreatePaymentIntentCommand;
import com.pixellabs.libs.eventbus.events.BookingExpiredIntegrationEvent;
import com.pixellabs.libs.eventbus.events.BookingFailedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.PaymentIntentFailedIntegrationEvent;
import com.pixellabs.libs.eventbus.events.PaymentIntentSucceededIntegrationEvent;
import com.pixellabs.reservation.infrastructure.orchestration.activities.BookingActivities;
import com.pixellabs.reservation.infrastructure.orchestration.models.BookingSagaRequest;
import com.pixellabs.reservation.infrastructure.orchestration.models.BookingSagaStatus;
import com.pixellabs.reservation.infrastructure.orchestration.models.WorkflowConstants;
import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Workflow;

import java.time.Duration;
import java.util.UUID;

public class BookingSagaWorkflowImpl implements BookingSagaWorkflow {
    private BookingSagaStatus status = BookingSagaStatus.INITIAL;
    private PaymentIntentSucceededIntegrationEvent paymentIntentSucceededEvent;
    private PaymentIntentFailedIntegrationEvent paymentIntentFailedEvent;

    private final BookingActivities activities =
        Workflow.newActivityStub(
            BookingActivities.class,
            ActivityOptions.newBuilder()
                .setStartToCloseTimeout(Duration.ofSeconds(30))
                .setScheduleToCloseTimeout(Duration.ofMinutes(5))
                .setRetryOptions(
                    RetryOptions.newBuilder()
                        .setInitialInterval(Duration.ofSeconds(2))
                        .setMaximumInterval(Duration.ofSeconds(30))
                        .setMaximumAttempts(5)
                        .build())
                .build());

    @Override
    public BookingSagaStatus execute(BookingSagaRequest request) {
        Workflow.getLogger(getClass())
            .info("Booking Saga started: {}", request.bookingId());

        // 1. Request payment
        status = BookingSagaStatus.PAYMENT_PENDING;
        CreatePaymentIntentCommand command =
            new CreatePaymentIntentCommand(
                UUID.fromString(request.correlateId()),
                UUID.fromString(request.bookingId()),
                UUID.fromString(request.userId()),
                request.price());
        activities.requestPayment(command);
        Workflow.getLogger(getClass())
            .info("Payment command published: {}", request.bookingId());

        // 2. Wait for the payment result
        boolean receivedPaymentResult = Workflow.await(
            Duration.ofMinutes(15), () ->
            paymentIntentSucceededEvent != null ||
                paymentIntentFailedEvent != null
        );
        if (!receivedPaymentResult) {
            // Payment expired
            BookingExpiredIntegrationEvent event = new BookingExpiredIntegrationEvent(
                UUID.fromString(request.correlateId()),
                UUID.fromString(request.bookingId()),
                UUID.fromString(request.vehicleId())
            );
            activities.expireBooking(event);
            status = BookingSagaStatus.EXPIRED;
            Workflow.getLogger(getClass()).info(
                "Booking expired: {}", request.bookingId());
            return status;
        }

        // 3. Payment successful
        if (paymentIntentSucceededEvent != null) {
            status = BookingSagaStatus.PAYMENT_COMPLETED;
            ConfirmBookingIntegrationCommand confirmBookingCommand = new ConfirmBookingIntegrationCommand(
                UUID.fromString(request.correlateId()),
                UUID.fromString(request.bookingId())
            );
            activities.confirmBooking(confirmBookingCommand);
            status = BookingSagaStatus.CONFIRMED;
            Workflow.getLogger(getClass()).info(
                "Booking confirmed: {}", request.bookingId());
            return status;
        }

        // 4. Payment failed
        status = BookingSagaStatus.PAYMENT_FAILED;
        BookingFailedIntegrationEvent event =
            new BookingFailedIntegrationEvent(
                UUID.fromString(request.correlateId()),
                UUID.fromString(request.bookingId())
            );
        activities.failBooking(event);
        status = BookingSagaStatus.FAILED;
        Workflow.getLogger(getClass()).warn(
            "Booking failed: {}", request.bookingId());

        return status;
    }

    @Override
    public void onPaymentIntentSucceeded(PaymentIntentSucceededIntegrationEvent event) {
        if (!isMatchingCorrelationId(event.correlateId())) {
            Workflow.getLogger(getClass()).warn(
                "Ignoring payment-completed event with mismatched correlation ID");
            return;
        }

        if (status == BookingSagaStatus.PAYMENT_PENDING
            && paymentIntentSucceededEvent == null
            && paymentIntentFailedEvent == null) {
            paymentIntentSucceededEvent = event;
        }
    }

    @Override
    public void onPaymentIntentFailed(PaymentIntentFailedIntegrationEvent event) {
        if (!isMatchingCorrelationId(event.correlateId())) {
            Workflow.getLogger(getClass()).warn(
                "Ignoring payment-failed event with mismatched correlation ID");
            return;
        }

        if (status == BookingSagaStatus.PAYMENT_PENDING
            && paymentIntentSucceededEvent == null
            && paymentIntentFailedEvent == null) {
            paymentIntentFailedEvent = event;
        }
    }

    private boolean isMatchingCorrelationId(Object eventCorrelationId) {
        return eventCorrelationId != null
            && eventCorrelationId.toString().equals(
            Workflow.getInfo().getWorkflowId().replace(
                WorkflowConstants.BOOKING_WORKFLOW_ID_PREFIX,
                ""));
    }

    @Override
    public BookingSagaStatus getStatus() {
        return status;
    }
}
