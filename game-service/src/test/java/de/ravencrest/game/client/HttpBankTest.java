package de.ravencrest.game.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class HttpBankTest {

  RestClient.Builder builder = RestClient.builder().baseUrl("http://bank");
  org.springframework.test.web.client.MockRestServiceServer server =
      org.springframework.test.web.client.MockRestServiceServer.bindTo(builder).build();
  HttpBank api = new HttpBank(builder.build());

  @Test
  void validResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/user/1/balance"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "{\"userId\":1,\"currentBalance\":0}",
                org.springframework.http.MediaType.APPLICATION_JSON));
    assertEquals(BigDecimal.ZERO, api.balance(1L));
    server.verify();
  }

  @Test
  void invalidResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/user/1/balance"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "{\"userId\":1,\"currentBalance\":-1}",
                org.springframework.http.MediaType.APPLICATION_JSON));
    assertThrows(RestClientException.class, () -> api.balance(1L));
  }

  @Test
  void emptyResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/user/1/balance"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "", org.springframework.http.MediaType.APPLICATION_JSON));
    assertThrows(RestClientException.class, () -> api.balance(1L));
  }

  @Test
  void checksReceipt() {
    var round = new de.ravencrest.game.model.Round(1L, BigDecimal.ONE, 7, UUID.randomUUID());
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/transaction/user/1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":-1}",
                org.springframework.http.MediaType.APPLICATION_JSON));
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/transaction/user/1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "{}", org.springframework.http.MediaType.APPLICATION_JSON));
    api.settle(round);
    assertThrows(RestClientException.class, () -> api.settle(round));
    server.verify();
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        "{}",
        "{\"transactionId\":0}",
        "{\"transactionId\":1}",
        "{\"transactionId\":1,\"userId\":1}",
        "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\"}",
        "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":1}"
      })
  void invalidReceipts(String json) {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/transaction/user/1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                json, org.springframework.http.MediaType.APPLICATION_JSON));
    var round = new de.ravencrest.game.model.Round(1L, BigDecimal.ONE, 0, UUID.randomUUID());
    assertThrows(RestClientException.class, () -> api.settle(round));
  }
}
