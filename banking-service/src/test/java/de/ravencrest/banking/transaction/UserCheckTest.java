package de.ravencrest.banking.transaction;






import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

class UserCheckTest {

  RestClient.Builder builder = RestClient.builder().baseUrl("http://bank");
  org.springframework.test.web.client.MockRestServiceServer server =
      org.springframework.test.web.client.MockRestServiceServer.bindTo(builder).build();
  UserCheck api = new UserCheck(builder.build());

  @Test
  void validResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/user/1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "{\"userId\":1}", org.springframework.http.MediaType.APPLICATION_JSON));
    api.require(1L);
    server.verify();
  }

  @Test
  void invalidResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/user/1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "{\"userId\":2}", org.springframework.http.MediaType.APPLICATION_JSON));
    assertThrows(RestClientException.class, () -> api.require(1L));
  }

  @Test
  void emptyResponse() {
    server
        .expect(
            org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo(
                "http://bank/user/1"))
        .andRespond(
            org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess(
                "", org.springframework.http.MediaType.APPLICATION_JSON));
    assertThrows(RestClientException.class, () -> api.require(1L));
  }
}
