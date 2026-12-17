package de.ravencrest.game;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClientException;

class ApplicationTest {

    @Test
    void clientUsesConfiguredAddress() {
        var client = new Application()
                .bankClient("http://bank/api");

        assertThrows(
                RestClientException.class,
                () -> client
                        .mutate()
                        .requestInterceptor(
                                (r, b, e) -> {
                                    assertEquals(
                                            "http://bank/api/test",
                                            r.getURI().toString());

                                    throw new java.io.IOException();
                                })
                        .build()
                        .get()
                        .uri("/test")
                        .retrieve()
                        .toBodilessEntity());
    }

    @Test
    void generatesOnlyValidStops() {
        var stops = new Application().stops();

        for (int i = 0; i < 10000; i++) {
            int stop = stops.getAsInt();

            assertTrue(
                    stop >= 0 && stop <= 7,
                    "Ungültiger Stopp: " + stop);
        }
    }
}