package de.ravencrest.game.model;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SlotRulesTest {

    @Test
    void correctWinMultiplier() {
        assertEquals(
                new BigDecimal("1.99"),
                SlotRules.WIN_MULTIPLIER);
    }

    @Test
    void correctWinProbability() {
        assertEquals(
                new BigDecimal("0.50"),
                SlotRules.WIN_PROBABILITY);
    }

    @Test
    void correctMaximumStake() {
        assertEquals(
                new BigDecimal("1000000"),
                SlotRules.MAX_STAKE);
    }

    @Test
    void correctHouseEdge() {
        assertEquals(
                new BigDecimal("0.005"),
                SlotRules.HOUSE_EDGE);
    }

    @Test
    void probabilitiesAreConsistent() {
        BigDecimal lossProbability =
                BigDecimal.ONE.subtract(SlotRules.WIN_PROBABILITY);

        assertEquals(
                0,
                lossProbability.compareTo(new BigDecimal("0.50")));
    }

    @Test
    void houseEdgeMatchesExpectedReturn() {
        BigDecimal expectedReturn =
                SlotRules.WIN_PROBABILITY.multiply(
                        SlotRules.WIN_MULTIPLIER);

        BigDecimal calculatedHouseEdge =
                BigDecimal.ONE.subtract(expectedReturn);

        assertEquals(
                0,
                expectedReturn.compareTo(new BigDecimal("0.995")));

        assertEquals(
                0,
                calculatedHouseEdge.compareTo(SlotRules.HOUSE_EDGE));
    }

    @Test
    void actualGameMatchesWinProbability() {
        int wins = 0;

        for (int stop = 0; stop < 8; stop++) {
            Round round = new Round(
                    1L, BigDecimal.TEN, stop, UUID.randomUUID());

            if (round.won()) {
                wins++;
            }
        }

        BigDecimal actualProbability =
                BigDecimal.valueOf(wins)
                        .divide(BigDecimal.valueOf(8));

        assertEquals(
                0,
                actualProbability.compareTo(SlotRules.WIN_PROBABILITY));
    }
}