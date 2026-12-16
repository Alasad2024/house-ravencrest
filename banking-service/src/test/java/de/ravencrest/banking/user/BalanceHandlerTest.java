package de.ravencrest.banking.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class BalanceHandlerTest {

  RestClient.Builder builder = RestClient.builder().baseUrl("http://bank");
  org.springframework.test.web.client.MockRestServiceServer server =
      org.springframework.test.web.client.MockRestServiceServer.bindTo(builder).build();
  BalanceHandler api = new BalanceHandler(builder.build());

  @Test
  void validResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/transactions?owner=1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "[{\"userId\":1,\"amount\":10},{\"userId\":1,\"amount\":-1}]",
                org.springframework.http.MediaType.APPLICATION_JSON));
    assertEquals(BigDecimal.valueOf(9), api.total(1L));
    server.verify();
  }

  @Test
  void invalidResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/transactions?owner=1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "[{\"userId\":2,\"amount\":4}]",
                org.springframework.http.MediaType.APPLICATION_JSON));
    assertThrows(RestClientException.class, () -> api.total(1L));
  }

  @Test
  void emptyResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/transactions?owner=1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "", org.springframework.http.MediaType.APPLICATION_JSON));
    assertThrows(RestClientException.class, () -> api.total(1L));
  }
}
