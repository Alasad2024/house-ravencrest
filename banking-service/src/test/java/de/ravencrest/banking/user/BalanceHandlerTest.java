package de.ravencrest.banking.user;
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
class BalanceHandlerTest {

RestClient.Builder builder=RestClient.builder().baseUrl("http://bank");
org.springframework.test.web.client.MockRestServiceServer server=org.springframework.test.web.client.MockRestServiceServer.bindTo(builder).build();
BalanceHandler api=new BalanceHandler(builder.build());
@Test void validResponse(){server.expect(org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo("http://bank/transactions?owner=1")).andRespond(org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess("[{\"userId\":1,\"amount\":10},{\"userId\":1,\"amount\":-1}]",org.springframework.http.MediaType.APPLICATION_JSON));assertEquals(BigDecimal.valueOf(9),api.total(1L));server.verify();}
@Test void invalidResponse(){server.expect(org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo("http://bank/transactions?owner=1")).andRespond(org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess("[{\"userId\":2,\"amount\":4}]",org.springframework.http.MediaType.APPLICATION_JSON));assertThrows(RestClientException.class,()->api.total(1L));}
@Test void emptyResponse(){server.expect(org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo("http://bank/transactions?owner=1")).andRespond(org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess("",org.springframework.http.MediaType.APPLICATION_JSON));assertThrows(RestClientException.class,()->api.total(1L));}

}
