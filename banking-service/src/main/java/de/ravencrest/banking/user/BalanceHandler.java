package de.ravencrest.banking.user;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class BalanceHandler {
  private final RestClient client;

  public BalanceHandler(RestClient client) {
    this.client = client;
  }

  @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
  record Line(Long userId, BigDecimal amount) {}

  public BigDecimal total(Long id) {
    var lines = client.get().uri("/transactions?owner={id}", id).retrieve().body(Line[].class);
    if (lines == null) throw new RestClientException("Missing ledger");
    BigDecimal total = BigDecimal.ZERO;
    for (var line : lines) {
      if (line == null || !id.equals(line.userId()) || line.amount() == null)
        throw new RestClientException("Invalid entry");
      total = total.add(line.amount());
    }
    return total;
  }
}
