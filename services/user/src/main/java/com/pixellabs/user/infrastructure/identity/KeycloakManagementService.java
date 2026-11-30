package com.pixellabs.user.infrastructure.identity;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
@RequiredArgsConstructor
public class KeycloakManagementService {
    private static final String ADMIN_USERS_ENDPOINT = "http://keycloak:8080/admin/realms/rent-acme/users/{id}";
    private final RestClient restClient;

    public KeycloakUserResponse getUserById(String id) {
        return restClient.get()
            .uri(ADMIN_USERS_ENDPOINT, id)
            .retrieve()
            .body(KeycloakUserResponse.class);
    }

    public boolean deleteUserById(String id) {
        return restClient.delete()
            .uri(ADMIN_USERS_ENDPOINT, id)
            .retrieve()
            .toBodilessEntity()
            .getStatusCode()
            .is2xxSuccessful();
    }
}
