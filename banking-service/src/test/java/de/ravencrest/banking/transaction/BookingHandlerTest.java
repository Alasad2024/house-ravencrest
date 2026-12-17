package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataAccessResourceFailureException;

class BookingHandlerTest {

    EntryRepository repo = mock(EntryRepository.class);
    UserVerifier check = mock(UserVerifier.class);
    BookingHandler handler = new BookingHandler(repo, check);
    UUID key = UUID.randomUUID();

    @Test
    void fundsMustCoverStakeEvenOnWin() {
        when(repo.total(1L)).thenReturn(BigDecimal.ONE);

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(1L, "slots", BigDecimal.TEN.negate(),
                        key, new BigDecimal("19.90")));

        verify(repo, never()).save(any());
    }

    @Test
    void retriesCannotPayTwice() {
        var debit = Entry.forRound(1L, BigDecimal.TEN.negate(), key);

        when(repo.findByRoundKeyOrderByAmount(key))
                .thenReturn(List.of(
                        debit,
                        Entry.forRound(1L, new BigDecimal("19.90"), key)));

        assertSame(debit,
                handler.book(1L, "slots", BigDecimal.TEN.negate(),
                        key, new BigDecimal("19.90")));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(1L, "slots", BigDecimal.TEN.negate(),
                        key, BigDecimal.ZERO));

        verify(repo, never()).save(any());
    }

    @Test
    void exactBalanceAndWin() {
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        assertTrue(
                handler.book(1L, "slots", BigDecimal.TEN.negate(),
                        key, new BigDecimal("19.90")).protectedEntry());

        verify(repo, times(2)).save(any());
    }

    @Test
    void invalidSettlement() {
        for (String value : List.of("1", "-1", "20"))
            assertThrows(
                    IllegalArgumentException.class,
                    () -> handler.book(1L, "slots", BigDecimal.TEN.negate(),
                            key, new BigDecimal(value)));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(1L, "bank", BigDecimal.TEN, key, null));

        verify(repo, never()).save(any());
    }

    @Test
    void movingCreditCannotOverdrawOldAccount() {
        var old = new Entry(1L, "bank", BigDecimal.TEN);

        when(repo.findById(3L)).thenReturn(Optional.of(old));
        when(repo.total(1L)).thenReturn(BigDecimal.ONE);

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.update(3L, 2L, "slots", BigDecimal.ONE));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.delete(3L));

        assertThrows(
                NoSuchElementException.class,
                () -> handler.delete(9L));

        verify(repo, never()).delete(any());
    }

    @Test
    void storageFailurePropagates() {
        when(repo.total(1L)).thenReturn(BigDecimal.ZERO);

        when(repo.save(any()))
                .thenThrow(new DataAccessResourceFailureException("db"));

        assertThrows(
                DataAccessException.class,
                () -> handler.book(1L, "bank", BigDecimal.TEN, null, null));
    }

    @Test
    void manualCreditAndTransfer() {
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);
        when(repo.total(2L)).thenReturn(BigDecimal.ZERO);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        var entry = handler.book(1L, "bank", BigDecimal.ONE, null, null);

        when(repo.findById(3L)).thenReturn(Optional.of(entry));

        assertEquals(1L,
                handler.update(3L, 1L, "bank", BigDecimal.TEN).userId());

        assertEquals(2L,
                handler.update(3L, 2L, "slots", BigDecimal.ONE).userId());

        when(repo.total(2L)).thenReturn(BigDecimal.ONE);

        assertSame(entry, handler.delete(3L));

        verify(repo).delete(entry);
    }

    @Test
    void lossAndProtectedEntry() {
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        var debit = handler.book(
                1L, "slots", BigDecimal.TEN.negate(), key, BigDecimal.ZERO);

        verify(repo).save(any());

        when(repo.findById(4L)).thenReturn(Optional.of(debit));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.delete(4L));

        when(repo.findByRoundKeyOrderByAmount(key))
                .thenReturn(List.of(debit));

        assertSame(debit,
                handler.book(1L, "slots", BigDecimal.TEN.negate(),
                        key, BigDecimal.ZERO));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(2L, "slots", BigDecimal.TEN.negate(),
                        key, BigDecimal.ZERO));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(1L, "slots", BigDecimal.ONE.negate(),
                        key, BigDecimal.ZERO));
    }

    @Test
    void invalidPairs() {
        for (String a : List.of("1", "-1.10", "-1000001"))
            assertThrows(
                    IllegalArgumentException.class,
                    () -> handler.book(1L, "slots", new BigDecimal(a),
                            key, BigDecimal.ZERO));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(1L, "bank", BigDecimal.ONE,
                        key, BigDecimal.ZERO));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(1L, "slots", BigDecimal.ONE,
                        null, BigDecimal.ZERO));

        verify(repo, never()).save(any());
    }

    @Test
    void rejectsWithdrawalAboveBalance() {
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(
                        1L, "bank", new BigDecimal("-10.01"),
                        null, null));

        verify(repo, never()).save(any());
    }

    @Test
    void allowsWithdrawalOfEntireBalance() {
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        var entry = handler.book(
                1L, "bank", BigDecimal.TEN.negate(), null, null);

        assertEquals(new BigDecimal("-10.00"), entry.amount());
        assertFalse(entry.protectedEntry());

        verify(repo).save(entry);
    }

    @Test
    void rejectsWithdrawalFromEmptyAccount() {
        when(repo.total(1L)).thenReturn(BigDecimal.ZERO);

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.book(
                        1L, "bank", new BigDecimal("-0.01"),
                        null, null));

        verify(repo, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 1.99",
            "1000000, 1990000.00"
    })
    void acceptsBoundaryStakes(String stakeValue, String payoutValue) {
        var stake = new BigDecimal(stakeValue);
        var payout = new BigDecimal(payoutValue);

        when(repo.total(1L)).thenReturn(stake);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        var debit = handler.book(
                1L, "slots", stake.negate(), key, payout);

        var captor = ArgumentCaptor.forClass(Entry.class);

        verify(repo, times(2)).save(captor.capture());

        var entries = captor.getAllValues();
        var credit = entries.get(1);

        assertSame(debit, entries.get(0));
        assertEquals(stake.negate().setScale(2), debit.amount());
        assertEquals(payout.setScale(2), credit.amount());

        assertEquals(1L, debit.userId());
        assertEquals(1L, credit.userId());

        assertEquals("slots", debit.party());
        assertEquals("slots", credit.party());

        assertTrue(debit.protectedEntry());
        assertTrue(credit.protectedEntry());
    }

    @Test
    void rejectsUpdateThatOverdrawsSameAccount() {
        var old = new Entry(1L, "bank", BigDecimal.TEN);

        when(repo.findById(3L)).thenReturn(Optional.of(old));
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.update(
                        3L, 1L, "bank", new BigDecimal("-0.01")));

        assertEquals(1L, old.userId());
        assertEquals("bank", old.party());
        assertEquals(new BigDecimal("10.00"), old.amount());
    }

    @Test
    void rejectsTransferThatOverdrawsNewAccount() {
        var old = new Entry(1L, "bank", BigDecimal.TEN);

        when(repo.findById(3L)).thenReturn(Optional.of(old));
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);
        when(repo.total(2L)).thenReturn(BigDecimal.ZERO);

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.update(
                        3L, 2L, "bank", new BigDecimal("-0.01")));

        assertEquals(1L, old.userId());
        assertEquals("bank", old.party());
        assertEquals(new BigDecimal("10.00"), old.amount());
    }

    @Test
    void rejectsUpdateOfProtectedEntry() {
        var old = Entry.forRound(
                1L, BigDecimal.TEN.negate(), key);

        when(repo.findById(4L)).thenReturn(Optional.of(old));

        assertThrows(
                IllegalArgumentException.class,
                () -> handler.update(
                        4L, 1L, "bank", BigDecimal.ONE));

        assertEquals(new BigDecimal("-10.00"), old.amount());
        assertEquals("slots", old.party());
        assertTrue(old.protectedEntry());

        verifyNoInteractions(check);
    }

    @Test
    void rejectsBookingForUnknownUser() {
        doThrow(new NoSuchElementException("Unknown user"))
                .when(check).require(99L);

        assertThrows(
                NoSuchElementException.class,
                () -> handler.book(
                        99L, "bank", BigDecimal.TEN, null, null));

        verify(check).require(99L);
        verify(repo, never()).total(any());
        verify(repo, never()).save(any());
    }

    @Test
    void payoutStorageFailurePropagates() {
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);

        when(repo.save(any()))
                .thenAnswer(i -> i.getArgument(0))
                .thenThrow(new DataAccessResourceFailureException(
                        "Payout storage failed"));

        assertThrows(
                DataAccessException.class,
                () -> handler.book(
                        1L, "slots", BigDecimal.TEN.negate(),
                        key, new BigDecimal("19.90")));

        verify(repo, times(2)).save(any());
    }

    @Test
    void verifiesBookingOrder() {
        when(repo.total(1L)).thenReturn(BigDecimal.TEN);
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        var entry = handler.book(
                1L, "bank", BigDecimal.ONE.negate(), null, null);

        var order = inOrder(repo, check);

        order.verify(repo).lockWrites();
        order.verify(check).require(1L);
        order.verify(repo).total(1L);
        order.verify(repo).save(entry);
    }
}