package de.ravencrest.game.service;

import de.ravencrest.game.model.Round;
import de.ravencrest.game.repository.RoundRepository;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.IntSupplier;
import org.springframework.stereotype.Service;

@Service
public class PlayService {
  private final RoundRepository repo;
  private final Bank bank;
  private final IntSupplier stops;

  public PlayService(RoundRepository repo, Bank bank, IntSupplier stops) {
    this.repo = repo;
    this.bank = bank;
    this.stops = stops;
  }

  // One game instance. Persist the draw before contacting the ledger so a retry never rerolls.
  public synchronized Round play(Long user, BigDecimal stake, UUID supplied) {
    Round.validate(user, stake);
    UUID key = supplied == null ? UUID.randomUUID() : supplied;
    var round = repo.findByRequestKey(key).orElseGet(() -> prepare(user, stake, key));
    if (!user.equals(round.userId()) || stake.compareTo(round.stake()) != 0)
      throw new IllegalArgumentException("Schlüssel bereits anders verwendet");
    if (round.hidden()) throw new NoSuchElementException();
    if (round.settled()) return round;
    bank.settle(round);
    round.settle();
    return repo.saveAndFlush(round);
  }

  private Round prepare(Long user, BigDecimal stake, UUID key) {
    if (bank.balance(user).compareTo(stake) < 0)
      throw new IllegalArgumentException("Guthaben reicht nicht aus");
    return repo.saveAndFlush(new Round(user, stake, stops.getAsInt(), key));
  }
}
