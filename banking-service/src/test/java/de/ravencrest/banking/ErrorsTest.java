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
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ErrorsTest {

@Test void mapsFailures(){
var errors=new Errors();
assertTrue(errors.missing().containsKey("error"));
assertEquals("X",errors.invalid(new IllegalArgumentException("X")).get("error"));
for(var status:List.of(HttpStatus.NOT_FOUND,HttpStatus.BAD_REQUEST,HttpStatus.CONFLICT)){
assertEquals(status.value()==409?503:status.value(),errors.remote(new HttpClientErrorException(status)).getStatusCode().value());
}
assertEquals(503,errors.remote(new ResourceAccessException("timeout")).getStatusCode().value());
}
}
