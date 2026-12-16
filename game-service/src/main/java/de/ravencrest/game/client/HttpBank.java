package de.ravencrest.game.client;

import de.ravencrest.game.model.Round;
import de.ravencrest.game.service.Bank;
import java.math.BigDecimal;
import java.util.UUID;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class HttpBank implements Bank {
  private final RestClient client;

  public HttpBank(RestClient client) {
    this.client = client;
  }

  @com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown = true)
  record Balance(Long userId, BigDecimal currentBalance) {}

  record Payment(String invoicingParty, BigDecimal amount, UUID roundKey, BigDecimal payout) {}

  record Receipt(Long transactionId, Long userId, String invoicingParty, BigDecimal amount) {}

  public BigDecimal balance(Long user) {
    var value = client.get().uri("/user/{id}/balance", user).retrieve().body(Balance.class);
    if (value == null
        || !user.equals(value.userId())
        || value.currentBalance() == null
        || value.currentBalance().signum() < 0) throw new RestClientException("Invalid balance");
    return value.currentBalance();
  }

  public void settle(Round round) {
    var payment = new Payment("slots", round.stake().negate(), round.key(), round.payout());
    var receipt =
        client
            .post()
            .uri("/transaction/user/{id}", round.userId())
            .body(payment)
            .retrieve()
            .body(Receipt.class);
    if (receipt == null
        || receipt.transactionId() == null
        || receipt.transactionId() <= 0
        || !round.userId().equals(receipt.userId())
        || !"slots".equals(receipt.invoicingParty())
        || receipt.amount() == null
        || payment.amount().compareTo(receipt.amount()) != 0)
      throw new RestClientException("Invalid receipt");
  }
}
