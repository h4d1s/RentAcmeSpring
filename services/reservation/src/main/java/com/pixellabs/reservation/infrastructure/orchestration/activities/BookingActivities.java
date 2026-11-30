package com.pixellabs.reservation.infrastructure.orchestration.activities;

import com.pixellabs.libs.eventbus.commands.ConfirmBookingIntegrationCommand;
import com.pixellabs.libs.eventbus.commands.CreatePaymentIntentCommand;
import com.pixellabs.libs.eventbus.events.BookingExpiredIntegrationEvent;
import com.pixellabs.libs.eventbus.events.BookingFailedIntegrationEvent;
import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface BookingActivities {
    @ActivityMethod
    void requestPayment(CreatePaymentIntentCommand command);

    @ActivityMethod
    void expireBooking(BookingExpiredIntegrationEvent event);

    @ActivityMethod
    void confirmBooking(ConfirmBookingIntegrationCommand command);

    @ActivityMethod
    void failBooking(BookingFailedIntegrationEvent event);
}
