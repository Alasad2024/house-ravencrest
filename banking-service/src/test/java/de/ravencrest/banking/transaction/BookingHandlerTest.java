package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class BookingHandlerTest {

  EntryRepository repo = mock(EntryRepository.class);
  UserCheck check = mock(UserCheck.class);
  BookingHandler handler = new BookingHandler(repo, check);
  UUID key = UUID.randomUUID();

  @Test
  void fundsMustCoverStakeEvenOnWin() {
    when(repo.total(1L)).thenReturn(BigDecimal.ONE);
    assertThrows(
        IllegalArgumentException.class,
        () -> handler.book(1L, "slots", BigDecimal.TEN.negate(), key, new BigDecimal("19.90")));
    verify(repo, never()).save(any());
  }

  @Test
  void retriesCannotPayTwice() {
    var debit = Entry.forRound(1L, BigDecimal.TEN.negate(), key);
    when(repo.findByRoundKeyOrderByAmount(key))
        .thenReturn(List.of(debit, Entry.forRound(1L, new BigDecimal("19.90"), key)));
    assertSame(
        debit, handler.book(1L, "slots", BigDecimal.TEN.negate(), key, new BigDecimal("19.90")));
    assertThrows(
        IllegalArgumentException.class,
        () -> handler.book(1L, "slots", BigDecimal.TEN.negate(), key, BigDecimal.ZERO));
    verify(repo, never()).save(any());
  }

  @Test
  void exactBalanceAndWin() {
    when(repo.total(1L)).thenReturn(BigDecimal.TEN);
    when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
    assertTrue(
        handler
            .book(1L, "slots", BigDecimal.TEN.negate(), key, new BigDecimal("19.90"))
            .protectedEntry());
    verify(repo, times(2)).save(any());
  }

  @Test
  void invalidSettlement() {
    for (String value : List.of("1", "-1", "20"))
      assertThrows(
          IllegalArgumentException.class,
          () -> handler.book(1L, "slots", BigDecimal.TEN.negate(), key, new BigDecimal(value)));
    assertThrows(
        IllegalArgumentException.class, () -> handler.book(1L, "bank", BigDecimal.TEN, key, null));
  }

  @Test
  void movingCreditCannotOverdrawOldAccount() {
    var old = new Entry(1L, "bank", BigDecimal.TEN);
    when(repo.findById(3L)).thenReturn(Optional.of(old));
    when(repo.total(1L)).thenReturn(BigDecimal.ONE);
    assertThrows(
        IllegalArgumentException.class, () -> handler.update(3L, 2L, "slots", BigDecimal.ONE));
    assertThrows(IllegalArgumentException.class, () -> handler.delete(3L));
    assertThrows(NoSuchElementException.class, () -> handler.delete(9L));
  }

  @Test
  void storageFailurePropagates() {
    when(repo.total(1L)).thenReturn(BigDecimal.ZERO);
    when(repo.save(any()))
        .thenThrow(new org.springframework.dao.DataAccessResourceFailureException("db"));
    assertThrows(
        org.springframework.dao.DataAccessException.class,
        () -> handler.book(1L, "bank", BigDecimal.TEN, null, null));
  }

  @Test
  void manualCreditAndTransfer() {
    when(repo.total(1L)).thenReturn(BigDecimal.TEN);
    when(repo.total(2L)).thenReturn(BigDecimal.ZERO);
    when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
    var entry = handler.book(1L, "bank", BigDecimal.ONE, null, null);
    when(repo.findById(3L)).thenReturn(Optional.of(entry));
    assertEquals(1L, handler.update(3L, 1L, "bank", BigDecimal.TEN).userId());
    assertEquals(2L, handler.update(3L, 2L, "slots", BigDecimal.ONE).userId());
    when(repo.total(2L)).thenReturn(BigDecimal.ONE);
    assertSame(entry, handler.delete(3L));
    verify(repo).delete(entry);
  }

  @Test
  void lossAndProtectedEntry() {
    when(repo.total(1L)).thenReturn(BigDecimal.TEN);
    when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
    var debit = handler.book(1L, "slots", BigDecimal.TEN.negate(), key, BigDecimal.ZERO);
    verify(repo).save(any());
    when(repo.findById(4L)).thenReturn(Optional.of(debit));
    assertThrows(IllegalArgumentException.class, () -> handler.delete(4L));
    when(repo.findByRoundKeyOrderByAmount(key)).thenReturn(List.of(debit));
    assertSame(debit, handler.book(1L, "slots", BigDecimal.TEN.negate(), key, BigDecimal.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> handler.book(2L, "slots", BigDecimal.TEN.negate(), key, BigDecimal.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> handler.book(1L, "slots", BigDecimal.ONE.negate(), key, BigDecimal.ZERO));
  }

  @Test
  void invalidPairs() {
    for (String a : List.of("1", "-1.10", "-1000001"))
      assertThrows(
          IllegalArgumentException.class,
          () -> handler.book(1L, "slots", new BigDecimal(a), key, BigDecimal.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> handler.book(1L, "bank", BigDecimal.ONE, key, BigDecimal.ZERO));
    assertThrows(
        IllegalArgumentException.class,
        () -> handler.book(1L, "slots", BigDecimal.ONE, null, BigDecimal.ZERO));
  }
}
