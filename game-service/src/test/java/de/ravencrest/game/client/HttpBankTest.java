package de.ravencrest.game.client;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import de.ravencrest.game.model.Round;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class HttpBankTest {

    RestClient.Builder builder =
            RestClient.builder().baseUrl("http://bank");

    MockRestServiceServer server =
            MockRestServiceServer.bindTo(builder).build();

    HttpBank api = new HttpBank(builder.build());

    @Test
    void validResponse() {
        server.expect(requestTo("http://bank/user/1/balance"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"userId\":1,\"currentBalance\":0}",
                        MediaType.APPLICATION_JSON));

        assertEquals(BigDecimal.ZERO, api.balance(1L));
        server.verify();
    }

    @Test
    void invalidResponse() {
        server.expect(requestTo("http://bank/user/1/balance"))
                .andRespond(withSuccess(
                        "{\"userId\":1,\"currentBalance\":-1}",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.balance(1L));

        server.verify();
    }

    @Test
    void emptyResponse() {
        server.expect(requestTo("http://bank/user/1/balance"))
                .andRespond(withSuccess(
                        "",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.balance(1L));

        server.verify();
    }

    @Test
    void rejectsWrongUserId() {
        server.expect(requestTo("http://bank/user/1/balance"))
                .andRespond(withSuccess(
                        "{\"userId\":2,\"currentBalance\":100}",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.balance(1L));

        server.verify();
    }

    @Test
    void rejectsNullBalance() {
        server.expect(requestTo("http://bank/user/1/balance"))
                .andRespond(withSuccess(
                        "{\"userId\":1,\"currentBalance\":null}",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.balance(1L));

        server.verify();
    }

    @Test
    void checksReceipt() {
        var round = new Round(
                1L, BigDecimal.ONE, 7, UUID.randomUUID());

        server.expect(requestTo("http://bank/transaction/user/1"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(
                        "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":-1}",
                        MediaType.APPLICATION_JSON));

        server.expect(requestTo("http://bank/transaction/user/1"))
                .andRespond(withSuccess(
                        "{}",
                        MediaType.APPLICATION_JSON));

        api.settle(round);

        assertThrows(RestClientException.class,
                () -> api.settle(round));

        server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "{}",
            "{\"transactionId\":0}",
            "{\"transactionId\":1}",
            "{\"transactionId\":1,\"userId\":1}",
            "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\"}",
            "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":1}",
            "{\"transactionId\":-1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":-1}",
            "{\"transactionId\":1,\"userId\":2,\"invoicingParty\":\"slots\",\"amount\":-1}",
            "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"bank\",\"amount\":-1}",
            "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":null}",
            "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":-1.01}"
    })
    void invalidReceipts(String json) {
        server.expect(requestTo("http://bank/transaction/user/1"))
                .andRespond(withSuccess(
                        json, MediaType.APPLICATION_JSON));

        var round = new Round(
                1L, BigDecimal.ONE, 0, UUID.randomUUID());

        assertThrows(RestClientException.class,
                () -> api.settle(round));

        server.verify();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0.01",
            "1000000.00",
            "1000000000.00"
    })
    void acceptsValidBalances(String amount) {
        server.expect(requestTo("http://bank/user/1/balance"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"userId\":1,\"currentBalance\":" + amount + "}",
                        MediaType.APPLICATION_JSON));

        assertEquals(
                new BigDecimal(amount), api.balance(1L));

        server.verify();
    }

    @Test
    void acceptsMaximumUserId() {
        long userId = Long.MAX_VALUE;

        server.expect(requestTo(
                        "http://bank/user/" + userId + "/balance"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(
                        "{\"userId\":" + userId
                                + ",\"currentBalance\":10}",
                        MediaType.APPLICATION_JSON));

        assertEquals(BigDecimal.TEN, api.balance(userId));

        server.verify();
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 7})
    void sendsCorrectPaymentData(int stop) {
        UUID key = UUID.randomUUID();

        var round = new Round(
                1L, BigDecimal.TEN, stop, key);

        server.expect(requestTo("http://bank/transaction/user/1"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.invoicingParty").value("slots"))
                .andExpect(jsonPath("$.amount").value(-10.0))
                .andExpect(jsonPath("$.roundKey").value(key.toString()))
                .andExpect(jsonPath("$.payout").value(
                        stop == 7 ? 19.90 : 0.0))
                .andRespond(withSuccess(
                        "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":-10}",
                        MediaType.APPLICATION_JSON));

        assertDoesNotThrow(() -> api.settle(round));

        server.verify();
    }

    @Test
    void sendsMaximumStakeCorrectly() {
        UUID key = UUID.randomUUID();

        var round = new Round(
                1L, new BigDecimal("1000000"), 7, key);

        server.expect(requestTo("http://bank/transaction/user/1"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.invoicingParty").value("slots"))
                .andExpect(jsonPath("$.amount").value(-1000000.0))
                .andExpect(jsonPath("$.roundKey").value(key.toString()))
                .andExpect(jsonPath("$.payout").value(1990000.0))
                .andRespond(withSuccess(
                        "{\"transactionId\":1,\"userId\":1,\"invoicingParty\":\"slots\",\"amount\":-1000000}",
                        MediaType.APPLICATION_JSON));

        assertDoesNotThrow(() -> api.settle(round));

        server.verify();
    }

    @Test
    void handlesUnknownUser() {
        server.expect(requestTo("http://bank/user/99/balance"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        var error = assertThrows(
                HttpClientErrorException.class,
                () -> api.balance(99L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());

        server.verify();
    }

    @Test
    void handlesUnavailableBankDuringBalanceRequest() {
        server.expect(requestTo("http://bank/user/1/balance"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        var error = assertThrows(
                HttpServerErrorException.class,
                () -> api.balance(1L));

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                error.getStatusCode());

        server.verify();
    }

    @Test
    void handlesUnavailableBankDuringSettlement() {
        var round = new Round(
                1L, BigDecimal.TEN, 7, UUID.randomUUID());

        server.expect(requestTo("http://bank/transaction/user/1"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        var error = assertThrows(
                HttpServerErrorException.class,
                () -> api.settle(round));

        assertEquals(
                HttpStatus.SERVICE_UNAVAILABLE,
                error.getStatusCode());

        server.verify();
    }

    @Test
    void handlesRejectedSettlement() {
        var round = new Round(
                1L, BigDecimal.TEN, 7, UUID.randomUUID());

        server.expect(requestTo("http://bank/transaction/user/1"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.BAD_REQUEST));

        var error = assertThrows(
                HttpClientErrorException.class,
                () -> api.settle(round));

        assertEquals(
                HttpStatus.BAD_REQUEST,
                error.getStatusCode());

        server.verify();
    }
}