package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;

import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EntryTest {

    @ParameterizedTest
    @ValueSource(strings = {
            "0.01",
            "-0.01",
            "1000000000.00",
            "-1000000000.00"
    })
    void acceptsValidAmounts(String amount) {
        assertEquals(
                new BigDecimal(amount),
                new Entry(1L, "slots", new BigDecimal(amount)).amount());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "0",
            "0.001",
            "-0.001",
            "1000000000.01",
            "-1000000000.01",
            "-1000000001"
    })
    void invalidAmounts(String amount) {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Entry(1L, "slots", new BigDecimal(amount)));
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
                () -> new Entry(userId, "bank", BigDecimal.ONE));
    }

    @ParameterizedTest
    @ValueSource(longs = {
            1L,
            Long.MAX_VALUE
    })
    void acceptsValidUserIds(long userId) {
        var entry = new Entry(userId, "bank", BigDecimal.ONE);

        assertEquals(userId, entry.userId());
    }

    @Test
    void rejectsMissingUser() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Entry(null, "slots", BigDecimal.ONE));
    }

    @Test
    void rejectsMissingAmount() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Entry(1L, "bank", null));
    }

    @Test
    void rejectsInvalidParty() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Entry(1L, "other", BigDecimal.ONE));

        assertThrows(
                IllegalArgumentException.class,
                () -> new Entry(1L, null, BigDecimal.ONE));
    }

    @Test
    void invalidChangePreservesData() {
        var entry = new Entry(1L, "slots", BigDecimal.TEN);

        assertThrows(
                IllegalArgumentException.class,
                () -> entry.change(2L, "other", BigDecimal.ONE));

        assertEquals(1L, entry.userId());
        assertEquals("slots", entry.party());
        assertEquals(new BigDecimal("10.00"), entry.amount());
        assertFalse(entry.protectedEntry());
    }

    @Test
    void normalizesDecimalPlaces() {
        var entry = new Entry(
                1L, "bank", new BigDecimal("1.2300"));

        assertEquals(new BigDecimal("1.23"), entry.amount());
        assertEquals(2, entry.amount().scale());
    }

    @Test
    void rejectsMissingRoundKey() {
        assertThrows(
                NullPointerException.class,
                () -> Entry.forRound(1L, BigDecimal.ONE, null));
    }

    @Test
    void protectsRoundEntry() {
        var entry = Entry.forRound(
                1L, BigDecimal.ONE, UUID.randomUUID());

        assertTrue(entry.protectedEntry());

        assertThrows(
                IllegalArgumentException.class,
                () -> entry.change(2L, "bank", BigDecimal.TEN));

        assertEquals(1L, entry.userId());
        assertEquals("slots", entry.party());
        assertEquals(new BigDecimal("1.00"), entry.amount());
        assertTrue(entry.protectedEntry());
    }
}