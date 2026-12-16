package de.ravencrest.game.model;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class RoundTest {

  @Test
  void allStops() {
    int wins = 0;
    for (int stop = 0; stop < 8; stop++) {
      var round = new Round(1L, BigDecimal.TEN, stop, UUID.randomUUID());
      boolean win = List.of(3, 5, 6, 7).contains(stop);
      assertEquals(win, round.won());
      assertEquals(0, round.payout().compareTo(new BigDecimal(win ? "19.90" : "0")));
      assertEquals(3, round.reels().length());
      if (round.won()) wins++;
    }
    assertEquals(4, wins);
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "-1", "1.01", "1000001", "1E+100"})
  void rejectsInvalidStake(String amount) {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Round(1L, new BigDecimal(amount), 0, UUID.randomUUID()));
  }

  @Test
  void validatesIdentityAndStop() {
    for (int stop : List.of(-1, 8, Integer.MAX_VALUE))
      assertThrows(
          IllegalArgumentException.class,
          () -> new Round(1L, BigDecimal.ONE, stop, UUID.randomUUID()));
    assertThrows(
        IllegalArgumentException.class, () -> new Round(0L, BigDecimal.ONE, 1, UUID.randomUUID()));
    assertThrows(IllegalArgumentException.class, () -> new Round(1L, null, 1, null));
    assertEquals(
        0,
        new Round(1L, new BigDecimal("1000000.00"), 7, UUID.randomUUID())
            .profit()
            .compareTo(new BigDecimal("990000")));
  }

  @Test
  void missingValues() {
    assertThrows(
        IllegalArgumentException.class,
        () -> new Round(null, BigDecimal.ONE, 0, UUID.randomUUID()));
    assertThrows(IllegalArgumentException.class, () -> new Round(1L, BigDecimal.ONE, 0, null));
  }
}
