package de.ravencrest.game.model;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.CsvSource;

class RoundTest {

    @ParameterizedTest
    @CsvSource({
            "0, 000, false",
            "1, 001, false",
            "2, 010, false",
            "3, 011, true",
            "4, 100, false",
            "5, 101, true",
            "6, 110, true",
            "7, 111, true"
    })
    void verifiesEveryPossibleResult(
            int stop, String reels, boolean win) {

        var round = new Round(
                1L, BigDecimal.TEN, stop, UUID.randomUUID());

        assertEquals(reels, round.reels());
        assertEquals(win, round.won());

        assertEquals(
                new BigDecimal(win ? "1.99" : "0"),
                round.multiplier());

        assertEquals(
                new BigDecimal(win ? "19.90" : "0.00"),
                round.payout());

        assertEquals(
                new BigDecimal(win ? "9.90" : "-10.00"),
                round.profit());
    }

    @Test
    void exactlyFourOfEightResultsWin() {
        int wins = 0;

        for (int stop = 0; stop < 8; stop++) {
            var round = new Round(
                    1L, BigDecimal.ONE, stop, UUID.randomUUID());

            if (round.won()) {
                wins++;
            }
        }

        assertEquals(4, wins);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "1",
            "2",
            "999999",
            "1000000",
            "1000000.00",
            "1.0000"
    })
    void acceptsValidStakes(String amount) {
        var stake = new BigDecimal(amount);

        var round = new Round(
                1L, stake, 0, UUID.randomUUID());

        assertEquals(stake.setScale(2), round.stake());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0",
            "-1",
            "-1000000",
            "0.01",
            "0.99",
            "1.01",
            "999999.99",
            "1000000.01",
            "1000001",
            "1E+100"
    })
    void rejectsInvalidStake(String amount) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Round(
                        1L,
                        new BigDecimal(amount),
                        0,
                        UUID.randomUUID()));
    }

    @ParameterizedTest
    @ValueSource(longs = {
            0L,
            -1L,
            Long.MIN_VALUE
    })
    void rejectsInvalidUserIds(long userId) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Round(
                        userId,
                        BigDecimal.ONE,
                        0,
                        UUID.randomUUID()));
    }

    @ParameterizedTest
    @ValueSource(longs = {
            1L,
            Long.MAX_VALUE
    })
    void acceptsValidUserIds(long userId) {
        var round = new Round(
                userId,
                BigDecimal.ONE,
                0,
                UUID.randomUUID());

        assertEquals(userId, round.userId());
    }

    @ParameterizedTest
    @ValueSource(ints = {
            -1,
            8,
            Integer.MIN_VALUE,
            Integer.MAX_VALUE
    })
    void rejectsInvalidStops(int stop) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Round(
                        1L,
                        BigDecimal.ONE,
                        stop,
                        UUID.randomUUID()));
    }

    @Test
    void rejectsMissingUser() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Round(
                        null,
                        BigDecimal.ONE,
                        0,
                        UUID.randomUUID()));
    }

    @Test
    void rejectsMissingStake() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Round(
                        1L,
                        null,
                        0,
                        UUID.randomUUID()));
    }

    @Test
    void rejectsMissingRequestKey() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Round(
                        1L,
                        BigDecimal.ONE,
                        0,
                        null));
    }

    @Test
    void preservesRequestKey() {
        UUID key = UUID.randomUUID();

        var round = new Round(
                1L, BigDecimal.ONE, 0, key);

        assertEquals(key, round.key());
    }

    @Test
    void calculatesMinimumStakeWin() {
        var round = new Round(
                1L, BigDecimal.ONE, 7, UUID.randomUUID());

        assertEquals(
                new BigDecimal("1.99"), round.payout());

        assertEquals(
                new BigDecimal("0.99"), round.profit());
    }

    @Test
    void calculatesMaximumStakeWin() {
        var round = new Round(
                1L,
                new BigDecimal("1000000"),
                7,
                UUID.randomUUID());

        assertEquals(
                new BigDecimal("1990000.00"), round.payout());

        assertEquals(
                new BigDecimal("990000.00"), round.profit());
    }

    @Test
    void calculatesMaximumStakeLoss() {
        var round = new Round(
                1L,
                new BigDecimal("1000000"),
                0,
                UUID.randomUUID());

        assertEquals(
                new BigDecimal("0.00"), round.payout());

        assertEquals(
                new BigDecimal("-1000000.00"), round.profit());
    }

    @Test
    void newRoundIsNotSettledOrHidden() {
        var round = new Round(
                1L, BigDecimal.ONE, 0, UUID.randomUUID());

        assertFalse(round.settled());
        assertFalse(round.hidden());
    }

    @Test
    void cannotHideUnsettledRound() {
        var round = new Round(
                1L, BigDecimal.ONE, 0, UUID.randomUUID());

        assertThrows(
                IllegalStateException.class,
                round::hide);

        assertFalse(round.settled());
        assertFalse(round.hidden());
    }

    @Test
    void canHideSettledRound() {
        var round = new Round(
                1L, BigDecimal.ONE, 0, UUID.randomUUID());

        round.settle();

        assertTrue(round.settled());
        assertFalse(round.hidden());

        round.hide();

        assertTrue(round.hidden());
        assertTrue(round.settled());
    }
}