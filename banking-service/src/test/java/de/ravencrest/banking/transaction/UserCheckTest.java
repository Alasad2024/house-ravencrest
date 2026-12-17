package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class UserCheckTest {

    RestClient.Builder builder =
            RestClient.builder().baseUrl("http://bank");

    MockRestServiceServer server =
            MockRestServiceServer.bindTo(builder).build();

    UserCheck api = new UserCheck(builder.build());

    @Test
    void validResponse() {
        server.expect(requestTo("http://bank/user/1"))
                .andRespond(withSuccess(
                        "{\"userId\":1}",
                        MediaType.APPLICATION_JSON));

        api.require(1L);
        server.verify();
    }

    @Test
    void invalidResponse() {
        server.expect(requestTo("http://bank/user/1"))
                .andRespond(withSuccess(
                        "{\"userId\":2}",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.require(1L));

        server.verify();
    }

    @Test
    void emptyResponse() {
        server.expect(requestTo("http://bank/user/1"))
                .andRespond(withSuccess(
                        "",
                        MediaType.APPLICATION_JSON));

        assertThrows(RestClientException.class,
                () -> api.require(1L));

        server.verify();
    }

    @Test
    void rejectsInvalidUserIds() {
        for (Long id : Arrays.asList(
                null, 0L, -1L, Long.MIN_VALUE)) {

            assertThrows(IllegalArgumentException.class,
                    () -> api.require(id));
        }

        server.verify();
    }

    @Test
    void acceptsMaximumUserId() {
        long id = Long.MAX_VALUE;

        server.expect(requestTo("http://bank/user/" + id))
                .andRespond(withSuccess(
                        "{\"userId\":" + id + "}",
                        MediaType.APPLICATION_JSON));

        assertDoesNotThrow(() -> api.require(id));

        server.verify();
    }
}