package de.ravencrest.game.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import de.ravencrest.game.model.Round;
import de.ravencrest.game.repository.RoundRepository;
import java.math.BigDecimal;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.function.IntSupplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.web.client.ResourceAccessException;

class PlayServiceTest {
  RoundRepository repo = mock(RoundRepository.class);
  Bank bank = mock(Bank.class);
  IntSupplier stops = mock(IntSupplier.class);
  PlayService service = new PlayService(repo, bank, stops);
  UUID key = UUID.randomUUID();

  @BeforeEach
  void init() {
    when(repo.saveAndFlush(any())).thenAnswer(i -> i.getArgument(0));
  }

  @Test
  void insufficient() {
    when(bank.balance(1L)).thenReturn(BigDecimal.ONE);
    assertThrows(IllegalArgumentException.class, () -> service.play(1L, BigDecimal.TEN, key));
    verifyNoInteractions(stops);
  }

  @Test
  void timeoutThenRetry() {
    var round = new Round(1L, BigDecimal.TEN, 7, key);
    when(repo.findByRequestKey(key)).thenReturn(Optional.of(round));
    doThrow(new ResourceAccessException("timeout")).doNothing().when(bank).settle(round);
    assertThrows(ResourceAccessException.class, () -> service.play(1L, BigDecimal.TEN, key));
    assertFalse(round.settled());
    assertTrue(service.play(1L, BigDecimal.TEN, key).settled());
    assertSame(round, service.play(1L, BigDecimal.TEN, key));
    verify(bank, times(2)).settle(round);
    verifyNoInteractions(stops);
    assertThrows(IllegalArgumentException.class, () -> service.play(2L, BigDecimal.TEN, key));
    round.hide();
    assertThrows(NoSuchElementException.class, () -> service.play(1L, BigDecimal.TEN, key));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 7})
  void normal(int index) {
    when(bank.balance(1L)).thenReturn(BigDecimal.TEN);
    when(stops.getAsInt()).thenReturn(index);
    var round = service.play(1L, BigDecimal.TEN, null);
    assertEquals(index == 7, round.won());
    verify(bank).settle(round);
    verify(repo, times(2)).saveAndFlush(round);
  }

  @Test
  void failedWritePreventsPayment() {
    when(bank.balance(1L)).thenReturn(BigDecimal.TEN);
    when(repo.saveAndFlush(any())).thenThrow(new IllegalStateException());
    assertThrows(IllegalStateException.class, () -> service.play(1L, BigDecimal.TEN, key));
    verify(bank, never()).settle(any());
  }
}
