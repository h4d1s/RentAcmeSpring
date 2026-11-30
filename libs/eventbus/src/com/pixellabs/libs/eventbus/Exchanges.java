package com.pixellabs.libs.eventbus;

public final class Exchanges {
    private Exchanges() {}

    public static final String BOOKING = "booking.exchange";
    public static final String BOOKING_DLX = "booking.dlx";

    public static final String PAYMENT = "payment.exchange";
    public static final String PAYMENT_DLX = "payment.dlx";

    public static final String USER = "user.exchange";
    public static final String USER_DLX = "user.dlx";

    public static final String INVENTORY = "inventory.exchange";
    public static final String INVENTORY_DLX = "inventory.dlx";

    public static final String KEYCLOAK = "amq.topic";
}
