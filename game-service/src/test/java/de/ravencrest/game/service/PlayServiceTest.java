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
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.web.client.ResourceAccessException;

class PlayServiceTest {

    RoundRepository repo = mock(RoundRepository.class);
    Bank bank = mock(Bank.class);
    IntSupplier stops = mock(IntSupplier.class);
    PlayService service = new PlayService(repo, bank, stops);
    UUID key = UUID.randomUUID();

    @BeforeEach
    void init() {
        when(repo.saveAndFlush(any()))
                .thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void insufficient() {
        when(bank.balance(1L)).thenReturn(BigDecimal.ONE);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.play(1L, BigDecimal.TEN, key));

        verifyNoInteractions(stops);
        verify(bank, never()).settle(any());
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void timeoutThenRetry() {
        var round = new Round(1L, BigDecimal.TEN, 7, key);

        when(repo.findByRequestKey(key))
                .thenReturn(Optional.of(round));

        doThrow(new ResourceAccessException("timeout"))
                .doNothing().when(bank).settle(round);

        assertThrows(
                ResourceAccessException.class,
                () -> service.play(1L, BigDecimal.TEN, key));

        assertFalse(round.settled());

        assertTrue(
                service.play(1L, BigDecimal.TEN, key).settled());

        assertSame(
                round, service.play(1L, BigDecimal.TEN, key));

        verify(bank, times(2)).settle(round);
        verifyNoInteractions(stops);

        assertThrows(
                IllegalArgumentException.class,
                () -> service.play(2L, BigDecimal.TEN, key));

        round.hide();

        assertThrows(
                NoSuchElementException.class,
                () -> service.play(1L, BigDecimal.TEN, key));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 7})
    void normal(int index) {
        when(bank.balance(1L)).thenReturn(BigDecimal.TEN);
        when(stops.getAsInt()).thenReturn(index);

        var round = service.play(1L, BigDecimal.TEN, null);

        assertEquals(index == 7, round.won());
        assertTrue(round.settled());
        assertNotNull(round.key());

        verify(bank).settle(round);
        verify(repo, times(2)).saveAndFlush(round);
    }

    @Test
    void failedWritePreventsPayment() {
        when(bank.balance(1L)).thenReturn(BigDecimal.TEN);

        when(repo.saveAndFlush(any()))
                .thenThrow(new IllegalStateException());

        assertThrows(
                IllegalStateException.class,
                () -> service.play(1L, BigDecimal.TEN, key));

        verify(bank, never()).settle(any());
    }

    @Test
    void rejectsChangedStakeForSameKey() {
        var round = new Round(1L, BigDecimal.TEN, 7, key);

        when(repo.findByRequestKey(key))
                .thenReturn(Optional.of(round));

        assertThrows(
                IllegalArgumentException.class,
                () -> service.play(
                        1L, BigDecimal.valueOf(20), key));

        verifyNoInteractions(bank, stops);
        verify(repo, never()).saveAndFlush(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {"1", "1000000"})
    void acceptsBoundaryStakes(String amount) {
        var stake = new BigDecimal(amount);

        when(bank.balance(1L)).thenReturn(stake);
        when(stops.getAsInt()).thenReturn(7);

        var round = service.play(1L, stake, key);

        assertEquals(stake.setScale(2), round.stake());
        assertEquals(key, round.key());
        assertTrue(round.won());
        assertTrue(round.settled());

        verify(bank).settle(round);
        verify(stops).getAsInt();
        verify(repo, times(2)).saveAndFlush(round);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0",
            "-1",
            "0.99",
            "1.01",
            "1000001",
            "1E+100"
    })
    void rejectsInvalidStakeBeforeProcessing(String amount) {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.play(
                        1L, new BigDecimal(amount), key));

        verifyNoInteractions(repo, bank, stops);
    }

    @ParameterizedTest
    @ValueSource(longs = {
            0L,
            -1L,
            Long.MIN_VALUE
    })
    void rejectsInvalidUserBeforeProcessing(long user) {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.play(user, BigDecimal.ONE, key));

        verifyNoInteractions(repo, bank, stops);
    }

    @Test
    void rejectsMissingUserBeforeProcessing() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.play(null, BigDecimal.ONE, key));

        verifyNoInteractions(repo, bank, stops);
    }

    @Test
    void rejectsMissingStakeBeforeProcessing() {
        assertThrows(
                IllegalArgumentException.class,
                () -> service.play(1L, null, key));

        verifyNoInteractions(repo, bank, stops);
    }

    @Test
    void unavailableBankPreventsDraw() {
        when(bank.balance(1L))
                .thenThrow(new ResourceAccessException(
                        "Bank unavailable"));

        assertThrows(
                ResourceAccessException.class,
                () -> service.play(1L, BigDecimal.TEN, key));

        verifyNoInteractions(stops);
        verify(bank, never()).settle(any());
        verify(repo, never()).saveAndFlush(any());
    }

    @Test
    void verifiesPlayOrder() {
        when(bank.balance(1L)).thenReturn(BigDecimal.TEN);
        when(stops.getAsInt()).thenReturn(7);

        var round = service.play(1L, BigDecimal.TEN, key);

        var order = inOrder(repo, bank, stops);

        order.verify(repo).findByRequestKey(key);
        order.verify(bank).balance(1L);
        order.verify(stops).getAsInt();
        order.verify(repo).saveAndFlush(round);
        order.verify(bank).settle(round);
        order.verify(repo).saveAndFlush(round);

        assertTrue(round.settled());
    }

    @Test
    void newRoundTimeoutThenRetryWithoutNewDraw() {
        when(bank.balance(1L)).thenReturn(BigDecimal.TEN);
        when(stops.getAsInt()).thenReturn(7);

        when(repo.saveAndFlush(any()))
                .thenAnswer(invocation -> {
                    Round saved = invocation.getArgument(0);

                    when(repo.findByRequestKey(saved.key()))
                            .thenReturn(Optional.of(saved));

                    return saved;
                });

        doThrow(new ResourceAccessException("timeout"))
                .doNothing().when(bank).settle(any());

        assertThrows(
                ResourceAccessException.class,
                () -> service.play(1L, BigDecimal.TEN, key));

        var pending = repo.findByRequestKey(key).orElseThrow();

        assertFalse(pending.settled());

        var completed = service.play(1L, BigDecimal.TEN, key);

        assertSame(pending, completed);
        assertEquals("111", completed.reels());
        assertTrue(completed.settled());

        verify(stops, times(1)).getAsInt();
        verify(bank, times(1)).balance(1L);
        verify(bank, times(2)).settle(pending);
        verify(repo, times(2)).saveAndFlush(pending);
    }

    @Test
    void finalStorageFailurePropagates() {
        when(bank.balance(1L)).thenReturn(BigDecimal.TEN);
        when(stops.getAsInt()).thenReturn(7);

        when(repo.saveAndFlush(any()))
                .thenAnswer(i -> i.getArgument(0))
                .thenThrow(new IllegalStateException(
                        "Final storage failed"));

        assertThrows(
                IllegalStateException.class,
                () -> service.play(1L, BigDecimal.TEN, key));

        verify(bank, times(1)).settle(any());
        verify(stops, times(1)).getAsInt();
        verify(repo, times(2)).saveAndFlush(any());
    }

    @Test
    void settledRoundDoesNotTriggerAnotherPayment() {
        var round = new Round(1L, BigDecimal.TEN, 7, key);
        round.settle();

        when(repo.findByRequestKey(key))
                .thenReturn(Optional.of(round));

        assertSame(
                round, service.play(1L, BigDecimal.TEN, key));

        verifyNoInteractions(bank, stops);
        verify(repo, never()).saveAndFlush(any());
    }
}