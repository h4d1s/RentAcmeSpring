package com.pixellabs.libs.eventbus.events;

public record KeycloakClientIntegrationEvent(
    String className,
    Long time,
    String resourceType,
    String operationType,
    String type,
    String realmId,
    String clientId,
    String userId,
    String sessionId,
    String ipAddress,
    String error,
    String representation,
    KeycloakAuthDetails keycloakAuthDetails
) {
    public static final String EVENT_TYPE = "keycloak.client";
    public String eventType() {
        return EVENT_TYPE;
    }
}