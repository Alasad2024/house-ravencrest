package de.ravencrest.banking.transaction;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class UserCheck implements UserVerifier {

    private final RestClient client;

    public UserCheck(RestClient client) {
        this.client = client;
    }

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
    record Identity(Long userId) {}

    @Override
    public void require(Long id) {
        if (id == null || id <= 0)
            throw new IllegalArgumentException("Positive Benutzer-ID erforderlich");

        var result = client.get().uri("/user/{id}", id).retrieve().body(Identity.class);

        if (result == null || !id.equals(result.userId()))
            throw new RestClientException("Invalid identity");
    }
}