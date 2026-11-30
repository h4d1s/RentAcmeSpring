package com.pixellabs.libs.eventbus;

public final class RoutingKeys {
    private RoutingKeys() {}

    public static final String EVENT_BOOKING_RESERVED = "event.booking.reserved";
    public static final String EVENT_BOOKING_CANCELED = "event.booking.canceled";
    public static final String EVENT_BOOKING_COMPLETED = "event.booking.completed";
    public static final String EVENT_BOOKING_FAILED = "event.booking.failed";
    public static final String EVENT_BOOKING_EXPIRED = "event.booking.expired";
    public static final String EVENT_BOOKING_NO_SHOW = "event.booking.no-show";
    public static final String EVENT_BOOKING_RETURNED = "event.booking.returned";
    public static final String COMMAND_BOOKING_CONFIRM = "command.booking.confirm";

    public static final String COMMAND_PAYMENT_INTENT_CREATE = "command.payment.intent.create";
    public static final String EVENT_PAYMENT_INTENT_CREATED = "event.payment.intent.created";
    public static final String EVENT_PAYMENT_INTENT_SUCCEEDED = "event.payment.intent.succeeded";
    public static final String EVENT_PAYMENT_INTENT_FAILED = "event.payment.intent.failed";
    public static final String EVENT_PAYMENT_INTENT_CANCELED = "event.payment.intent.canceled";

    public static final String EVENT_USER_CREATED = "event.user.created";

    public static final String EVENT_VEHICLE_LOCKED = "event.vehicle.locked";
    public static final String EVENT_VEHICLE_UNLOCKED = "event.vehicle.unlocked";
    public static final String COMMAND_VEHICLE_LOCK = "command.vehicle.unlock";
    public static final String COMMAND_VEHICLE_UNLOCK = "command.vehicle.unlock";
    public static final String EVENT_VEHICLE_UNAVAILABLE = "event.vehicle.unavailable";

    public static final String EVENT_KEYCLOAK_CLIENT = "KK.EVENT.CLIENT.rent-acme.#";
    public static final String EVENT_KEYCLOAK_ADMIN = "KK.EVENT.ADMIN.rent-acme.#";
}
