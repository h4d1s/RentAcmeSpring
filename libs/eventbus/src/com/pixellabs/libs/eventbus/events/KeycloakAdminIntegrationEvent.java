package com.pixellabs.libs.eventbus.events;

public record KeycloakAdminIntegrationEvent(
    Long time,
    String realmId,
    KeycloakAuthDetails keycloakAuthDetails,
    String resourceType,
    String resourceTypeAsString,
    String operationType,
    String resourcePath,
    String representation,
    String error
) {
    public static final String EVENT_TYPE = "keycloak.admin";
    public String eventType() {
        return EVENT_TYPE;
    }
}

