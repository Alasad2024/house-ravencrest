package de.ravencrest.game.service;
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
 
@Service
public class PlayService{
private final RoundRepository repo;
private final Bank bank;
private final IntSupplier stops;
public PlayService(RoundRepository repo,Bank bank,IntSupplier stops){this.repo=repo;this.bank=bank;this.stops=stops;}
// One game instance. Persist the draw before contacting the ledger so a retry never rerolls.
public synchronized Round play(Long user,BigDecimal stake,UUID supplied){
Round.validate(user,stake);
UUID key=supplied==null?UUID.randomUUID():supplied;
var round=repo.findByRequestKey(key).orElseGet(()->prepare(user,stake,key));
if(!user.equals(round.userId())||stake.compareTo(round.stake())!=0)throw new IllegalArgumentException("Schlüssel bereits anders verwendet");
if(round.hidden())throw new NoSuchElementException();
if(round.settled())return round;
bank.settle(round);
round.settle();
return repo.saveAndFlush(round);
}
private Round prepare(Long user,BigDecimal stake,UUID key){
if(bank.balance(user).compareTo(stake)<0)throw new IllegalArgumentException("Guthaben reicht nicht aus");
return repo.saveAndFlush(new Round(user,stake,stops.getAsInt(),key));
}
}
