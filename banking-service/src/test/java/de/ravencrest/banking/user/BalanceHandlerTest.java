package de.ravencrest.banking.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class BalanceHandlerTest {

    RestClient.Builder builder =
            RestClient.builder().baseUrl("http://bank");

    MockRestServiceServer server =
            MockRestServiceServer.bindTo(builder).build();

    BalanceHandler api = new BalanceHandler(builder.build());

    @Test
    void validResponse() {
        server.expect(requestTo("http://bank/transactions?owner=1"))
                .andRespond(withSuccess(
                        "[{\"userId\":1,\"amount\":10},{\"userId\":1,\"amount\":-1}]",
                        MediaType.APPLICATION_JSON));

        assertEquals(BigDecimal.valueOf(9), api.total(1L));
        server.verify();
    }

    @Test
    void invalidResponse() {
        server.expect(requestTo("http://bank/transactions?owner=1"))
                .andRespond(withSuccess(
                        "[{\"userId\":2,\"amount\":4}]",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.total(1L));

        server.verify();
    }

    @Test
    void emptyResponse() {
        server.expect(requestTo("http://bank/transactions?owner=1"))
                .andRespond(withSuccess(
                        "",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.total(1L));

        server.verify();
    }

    @Test
    void rejectsNullTransaction() {
        server.expect(requestTo("http://bank/transactions?owner=1"))
                .andRespond(withSuccess(
                        "[null]",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.total(1L));

        server.verify();
    }

    @Test
    void rejectsNullAmount() {
        server.expect(requestTo("http://bank/transactions?owner=1"))
                .andRespond(withSuccess(
                        "[{\"userId\":1,\"amount\":null}]",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.total(1L));

        server.verify();
    }

    @Test
    void returnsZeroForEmptyTransactionList() {
        server.expect(requestTo("http://bank/transactions?owner=1"))
                .andRespond(withSuccess(
                        "[]",
                        MediaType.APPLICATION_JSON));

        assertEquals(BigDecimal.ZERO, api.total(1L));
        server.verify();
    }
}