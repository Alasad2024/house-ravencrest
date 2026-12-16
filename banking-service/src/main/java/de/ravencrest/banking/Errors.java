package de.ravencrest.banking;

import java.util.Map;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;

@RestControllerAdvice
public class Errors {
  @ExceptionHandler(IllegalArgumentException.class)
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  Map<String, String> invalid(IllegalArgumentException ex) {
    return Map.of("error", ex.getMessage());
  }

  @ExceptionHandler(NoSuchElementException.class)
  @ResponseStatus(HttpStatus.NOT_FOUND)
  Map<String, String> missing() {
    return Map.of("error", "Datensatz fehlt");
  }

  @ExceptionHandler(RestClientException.class)
  org.springframework.http.ResponseEntity<Map<String, String>> remote(RestClientException ex) {
    if (ex instanceof HttpClientErrorException err) {
      if (err.getStatusCode().value() == 404)
        return org.springframework.http.ResponseEntity.status(404).body(missing());
      if (err.getStatusCode().value() == 400)
        return org.springframework.http.ResponseEntity.badRequest()
            .body(Map.of("error", "Buchung abgelehnt"));
    }
    return org.springframework.http.ResponseEntity.status(503)
        .body(Map.of("error", "Bankantwort fehlt oder ist ungültig"));
  }

  @ExceptionHandler({
    org.springframework.http.converter.HttpMessageNotReadableException.class,
    org.springframework.web.bind.MethodArgumentNotValidException.class,
    org.springframework.web.method.annotation.MethodArgumentTypeMismatchException.class
  })
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  Map<String, String> malformed() {
    return Map.of("error", "Anfragedaten oder ID ungültig");
  }
}
