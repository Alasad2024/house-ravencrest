package de.ravencrest.game.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.ravencrest.game.model.Round;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class StatisticsTest {
  @Test
  void empty() {
    var stats = Statistics.from(1L, List.of());
    assertEquals(0, stats.rounds());
    assertEquals(0, stats.netProfit().signum());
    assertEquals(1L, stats.userId());
  }

  @Test
  void countsDistinctAndSumsNet() {
    var stats =
        Statistics.from(
            null,
            List.of(
                new Round(1L, BigDecimal.TEN, 7, UUID.randomUUID()),
                new Round(1L, BigDecimal.TEN, 0, UUID.randomUUID()),
                new Round(2L, BigDecimal.ONE, 2, UUID.randomUUID())));
    assertEquals(2, stats.players());
    assertEquals(3, stats.rounds());
    assertEquals(1, stats.wins());
    assertEquals(2, stats.losses());
    assertEquals(new BigDecimal("9.90"), stats.winSum());
    assertEquals(new BigDecimal("11.00"), stats.lossSum());
    assertEquals(new BigDecimal("-1.10"), stats.netProfit());
  }
}
