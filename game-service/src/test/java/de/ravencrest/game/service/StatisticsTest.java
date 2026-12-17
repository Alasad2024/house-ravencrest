package de.ravencrest.game.service;

import static org.junit.jupiter.api.Assertions.*;

import de.ravencrest.game.model.Round;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class StatisticsTest {

    @Test
    void empty() {
        var stats = Statistics.from(1L, List.of());

        assertEquals(1L, stats.userId());
        assertEquals(0, stats.players());
        assertEquals(0, stats.rounds());
        assertEquals(0, stats.wins());
        assertEquals(0, stats.losses());
        assertEquals(BigDecimal.ZERO, stats.winSum());
        assertEquals(BigDecimal.ZERO, stats.lossSum());
        assertEquals(BigDecimal.ZERO, stats.netProfit());
        assertEquals("PLAYER", stats.perspective());
    }

    @Test
    void countsDistinctAndSumsNet() {
        var stats = Statistics.from(
                null,
                List.of(
                        new Round(1L, BigDecimal.TEN, 7, UUID.randomUUID()),
                        new Round(1L, BigDecimal.TEN, 0, UUID.randomUUID()),
                        new Round(2L, BigDecimal.ONE, 2, UUID.randomUUID())
                ));

        assertNull(stats.userId());
        assertEquals(2, stats.players());
        assertEquals(3, stats.rounds());
        assertEquals(1, stats.wins());
        assertEquals(2, stats.losses());
        assertEquals(new BigDecimal("9.90"), stats.winSum());
        assertEquals(new BigDecimal("11.00"), stats.lossSum());
        assertEquals(new BigDecimal("-1.10"), stats.netProfit());
        assertEquals("PLAYER", stats.perspective());
    }

    @Test
    void onlyWins() {
        var stats = Statistics.from(
                1L,
                List.of(
                        new Round(1L, BigDecimal.TEN, 7, UUID.randomUUID()),
                        new Round(1L, BigDecimal.TEN, 3, UUID.randomUUID())
                ));

        assertEquals(1, stats.players());
        assertEquals(2, stats.rounds());
        assertEquals(2, stats.wins());
        assertEquals(0, stats.losses());
        assertEquals(new BigDecimal("19.80"), stats.winSum());
        assertEquals(BigDecimal.ZERO, stats.lossSum());
        assertEquals(new BigDecimal("19.80"), stats.netProfit());
    }

    @Test
    void onlyLosses() {
        var stats = Statistics.from(
                1L,
                List.of(
                        new Round(1L, BigDecimal.TEN, 0, UUID.randomUUID()),
                        new Round(1L, BigDecimal.ONE, 1, UUID.randomUUID())
                ));

        assertEquals(1, stats.players());
        assertEquals(2, stats.rounds());
        assertEquals(0, stats.wins());
        assertEquals(2, stats.losses());
        assertEquals(BigDecimal.ZERO, stats.winSum());
        assertEquals(new BigDecimal("11.00"), stats.lossSum());
        assertEquals(new BigDecimal("-11.00"), stats.netProfit());
    }

    @Test
    void handlesMaximumStakes() {
        var stake = new BigDecimal("1000000");

        var stats = Statistics.from(
                null,
                List.of(
                        new Round(1L, stake, 7, UUID.randomUUID()),
                        new Round(2L, stake, 0, UUID.randomUUID())
                ));

        assertEquals(2, stats.players());
        assertEquals(2, stats.rounds());
        assertEquals(1, stats.wins());
        assertEquals(1, stats.losses());
        assertEquals(new BigDecimal("990000.00"), stats.winSum());
        assertEquals(new BigDecimal("1000000.00"), stats.lossSum());
        assertEquals(new BigDecimal("-10000.00"), stats.netProfit());
    }

    @Test
    void handlesBalancedProfitAndLoss() {
        var stats = Statistics.from(
                1L,
                List.of(
                        new Round(1L, new BigDecimal("100"), 7, UUID.randomUUID()),
                        new Round(1L, new BigDecimal("99"), 0, UUID.randomUUID())
                ));

        assertEquals(1, stats.players());
        assertEquals(2, stats.rounds());
        assertEquals(1, stats.wins());
        assertEquals(1, stats.losses());
        assertEquals(new BigDecimal("99.00"), stats.winSum());
        assertEquals(new BigDecimal("99.00"), stats.lossSum());
        assertEquals(new BigDecimal("0.00"), stats.netProfit());
    }
}