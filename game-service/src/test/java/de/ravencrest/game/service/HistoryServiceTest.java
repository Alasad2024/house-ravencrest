package de.ravencrest.game.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class HistoryServiceTest {

  @Test
  void onlySettledRoundsCanBeHidden() {
    var repo = mock(de.ravencrest.game.repository.RoundRepository.class);
    var bank = mock(Bank.class);
    var history = new HistoryService(repo, bank);
    assertThrows(NoSuchElementException.class, () -> history.get(1L));
    var round = new de.ravencrest.game.model.Round(2L, BigDecimal.ONE, 0, UUID.randomUUID());
    when(repo.findByIdAndSettledTrueAndHiddenFalse(1L)).thenReturn(Optional.of(round));
    assertThrows(IllegalStateException.class, () -> history.delete(1L));
    round.settle();
    assertTrue(history.delete(1L).hidden());
    history.stats(null);
    verifyNoInteractions(bank);
    history.stats(2L);
    verify(bank).balance(2L);
  }
}
