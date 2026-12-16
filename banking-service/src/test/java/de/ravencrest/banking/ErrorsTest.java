package de.ravencrest.banking;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

class ErrorsTest {

  @Test
  void mapsFailures() {
    var errors = new Errors();
    assertTrue(errors.malformed().containsKey("error"));
    assertTrue(errors.missing().containsKey("error"));
    assertEquals("X", errors.invalid(new IllegalArgumentException("X")).get("error"));
    for (var status : List.of(HttpStatus.NOT_FOUND, HttpStatus.BAD_REQUEST, HttpStatus.CONFLICT)) {
      assertEquals(
          status.value() == 409 ? 503 : status.value(),
          errors.remote(new HttpClientErrorException(status)).getStatusCode().value());
    }
    assertEquals(
        503, errors.remote(new ResourceAccessException("timeout")).getStatusCode().value());
  }
}
