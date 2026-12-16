package de.ravencrest.game.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.ravencrest.game.model.Round;
import de.ravencrest.game.service.HistoryService;
import de.ravencrest.game.service.PlayService;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class GameControllerTest {
  @Test
  void rulesAgreeWithEveryStop() {
    var service = mock(PlayService.class);
    var history = mock(HistoryService.class);
    var api = new GameController(service, history);
    assertTrue(api.rules().win().contains("zwei"));
    for (int i = 0; i < 8; i++) {
      var round = new Round(1L, BigDecimal.ONE, i, UUID.randomUUID());
      when(service.play(1L, BigDecimal.ONE, null)).thenReturn(round);
      when(history.get(3L)).thenReturn(round);
      when(history.games(null)).thenReturn(List.of(round));
      when(history.games(1L)).thenReturn(List.of(round));
      when(history.delete(3L)).thenReturn(round);
      var result = api.play(new GameController.Bet(1L, BigDecimal.ONE), null);
      assertEquals(
          round.won() ? api.chances().winMultiplier() : api.chances().lossMultiplier(),
          result.multiplier());
      assertEquals(api.get(3L), result);
      assertEquals(api.all(), api.user(1L));
      assertEquals(result, api.delete(3L));
    }
    api.stats();
    api.statsFor(1L);
    verify(history).stats(null);
    verify(history).stats(1L);
  }
}
