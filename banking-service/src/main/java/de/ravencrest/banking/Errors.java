package de.ravencrest.banking;
import java.math.BigDecimal;
import java.util.*;
import java.util.function.IntSupplier;
import java.time.Duration;
import java.util.concurrent.*;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.stereotype.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.jpa.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.client.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Schema;

@RestControllerAdvice
public class Errors {
@ExceptionHandler(IllegalArgumentException.class) @ResponseStatus(HttpStatus.BAD_REQUEST)
Map<String,String> invalid(IllegalArgumentException ex){return Map.of("error",ex.getMessage());}
@ExceptionHandler(NoSuchElementException.class) @ResponseStatus(HttpStatus.NOT_FOUND)
Map<String,String> missing(){return Map.of("error","Datensatz fehlt");}
@ExceptionHandler(RestClientException.class)
org.springframework.http.ResponseEntity<Map<String,String>> remote(RestClientException ex){
if(ex instanceof HttpClientErrorException err){
if(err.getStatusCode().value()==404)return org.springframework.http.ResponseEntity.status(404).body(missing());
if(err.getStatusCode().value()==400)return org.springframework.http.ResponseEntity.badRequest().body(Map.of("error","Buchung abgelehnt"));
}
return org.springframework.http.ResponseEntity.status(503).body(Map.of("error","Bankantwort fehlt oder ist ungültig"));
}
}
