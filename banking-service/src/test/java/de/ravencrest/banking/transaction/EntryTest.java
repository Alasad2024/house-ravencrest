package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class EntryTest {

  @Test
  void acceptsBothSigns() {
    for (String amount : List.of("0.01", "-0.01", "1000000000.00"))
      assertEquals(new BigDecimal(amount), new Entry(1L, "slots", new BigDecimal(amount)).amount());
  }

  @ParameterizedTest
  @ValueSource(strings = {"0", "0.001", "-0.001", "1000000000.01", "-1000000001"})
  void invalidAmounts(String a) {
    assertThrows(IllegalArgumentException.class, () -> new Entry(1L, "slots", new BigDecimal(a)));
  }

  @Test
  void invalidChangePreservesData() {
    var entry = new Entry(1L, "slots", BigDecimal.TEN);
    assertThrows(IllegalArgumentException.class, () -> entry.change(2L, "other", BigDecimal.ONE));
    assertEquals(1L, entry.userId());
    assertThrows(IllegalArgumentException.class, () -> new Entry(null, "slots", BigDecimal.ONE));
    assertThrows(IllegalArgumentException.class, () -> new Entry(1L, null, null));
  }

  @Test
  void rejectsMissingAmountOrOwner() {
    assertThrows(IllegalArgumentException.class, () -> new Entry(0L, "bank", BigDecimal.ONE));
    assertThrows(IllegalArgumentException.class, () -> new Entry(1L, "bank", null));
    var row = Entry.forRound(1L, BigDecimal.ONE, UUID.randomUUID());
    assertThrows(IllegalArgumentException.class, () -> row.change(1L, "bank", BigDecimal.TEN));
  }
}
