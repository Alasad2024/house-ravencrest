package de.ravencrest.banking;






import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;
import org.springframework.web.client.RestClientException;

class ApplicationTest {

  @Test
  void clientUsesConfiguredAddress() {
    var client = new Application().bankClient("http://bank/api");

    assertThrows(
        RestClientException.class,
        () ->
            client
                .mutate()
                .requestInterceptor(
                    (r, b, e) -> {
                      assertEquals("http://bank/api/test", r.getURI().toString());
                      throw new java.io.IOException();
                    })
                .build()
                .get()
                .uri("/test")
                .retrieve()
                .toBodilessEntity());
  }
}
