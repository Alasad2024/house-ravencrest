package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class TransactionControllerTest {

  @Test
  void mapsRowsAndHidesIdAfterDeletion() {
    var history = mock(HistoryHandler.class);
    var bookings = mock(BookingHandler.class);
    var api = new TransactionController(history, bookings);
    var row = new Entry(1L, "slots", BigDecimal.TEN);
    when(history.get(2L)).thenReturn(row);
    when(history.all(null)).thenReturn(List.of(row));
    when(history.byParty("slots")).thenReturn(List.of(row));
    when(history.byUser(1L)).thenReturn(List.of(row));
    when(bookings.book(1L, "slots", row.amount(), null, null)).thenReturn(row);
    when(bookings.update(2L, 1L, "slots", row.amount())).thenReturn(row);
    when(bookings.delete(2L)).thenReturn(row);
    var change = new TransactionController.Change("slots", 1L, row.amount());
    assertEquals(
        api.get(2L),
        api.create(1L, new TransactionController.Booking("slots", row.amount(), null, null)));
    assertEquals(api.update(2L, change), api.get(2L));
    assertEquals(api.party("slots"), api.all(null));
    assertEquals(api.user(1L), List.of(api.get(2L)));
    assertEquals(change, api.delete(2L));
  }
}
