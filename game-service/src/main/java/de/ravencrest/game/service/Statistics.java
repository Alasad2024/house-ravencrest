package de.ravencrest.game.service;

import de.ravencrest.game.model.Round;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public record Statistics(
    Long userId,
    long players,
    long rounds,
    long wins,
    long losses,
    BigDecimal winSum,
    BigDecimal lossSum,
    BigDecimal netProfit,
    String perspective) {
  public static Statistics from(Long id, List<Round> rounds) {
    Set<Long> players = new HashSet<>();
    long wins = 0;
    BigDecimal gains = BigDecimal.ZERO, losses = BigDecimal.ZERO;
    for (var round : rounds) {
      players.add(round.userId());
      if (round.won()) {
        wins++;
        gains = gains.add(round.profit());
      } else losses = losses.add(round.stake());
    }
    return new Statistics(
        id,
        players.size(),
        rounds.size(),
        wins,
        rounds.size() - wins,
        gains,
        losses,
        gains.subtract(losses),
        "PLAYER");
  }
}
