package de.ravencrest.game.client;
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
import de.ravencrest.game.model.Round;
 import de.ravencrest.game.repository.RoundRepository;
 import de.ravencrest.game.service.*;
 
@Component
public class HttpBank implements Bank{
private final RestClient client;
public HttpBank(RestClient client){this.client=client;}
@com.fasterxml.jackson.annotation.JsonIgnoreProperties(ignoreUnknown=true)
record Balance(Long userId,BigDecimal currentBalance){}
record Payment(String invoicingParty,BigDecimal amount,UUID roundKey,BigDecimal payout){}
record Receipt(Long transactionId,Long userId,String invoicingParty,BigDecimal amount){}
public BigDecimal balance(Long user){
var value=client.get().uri("/user/{id}/balance",user).retrieve().body(Balance.class);
if(value==null||!user.equals(value.userId())||value.currentBalance()==null||value.currentBalance().signum()<0)
throw new RestClientException("Invalid balance");
return value.currentBalance();
}
public void settle(Round round){
var payment=new Payment("slots",round.stake().negate(),round.key(),round.payout());
var receipt=client.post().uri("/transaction/user/{id}",round.userId()).body(payment).retrieve().body(Receipt.class);
if(receipt==null||receipt.transactionId()==null||receipt.transactionId()<=0||!round.userId().equals(receipt.userId())||!"slots".equals(receipt.invoicingParty())||receipt.amount()==null||payment.amount().compareTo(receipt.amount())!=0)
throw new RestClientException("Invalid receipt");
}
}
