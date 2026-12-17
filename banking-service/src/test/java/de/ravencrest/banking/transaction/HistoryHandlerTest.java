package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

class HistoryHandlerTest {

    EntryRepository repo = mock(EntryRepository.class);
    UserVerifier check = mock(UserVerifier.class);
    HistoryHandler history = new HistoryHandler(repo, check);

    @Test
    void returnsExistingTransaction() {
        var entry = new Entry(1L, "bank", BigDecimal.TEN);

        when(repo.findById(1L))
                .thenReturn(Optional.of(entry));

        assertSame(entry, history.get(1L));

        verify(repo).findById(1L);
    }

    @Test
    void rejectsUnknownTransaction() {
        when(repo.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> history.get(99L));
    }

    @Test
    void returnsAllTransactions() {
        var entry = new Entry(1L, "bank", BigDecimal.TEN);

        when(repo.findAll(Sort.by("id")))
                .thenReturn(List.of(entry));

        assertEquals(List.of(entry), history.all(null));

        verifyNoInteractions(check);
    }

    @Test
    void filtersTransactionsByOwner() {
        var entry = new Entry(1L, "bank", BigDecimal.TEN);

        when(repo.findByUserIdOrderById(1L))
                .thenReturn(List.of(entry));

        assertEquals(List.of(entry), history.all(1L));

        verifyNoInteractions(check);
    }

    @Test
    void filtersTransactionsByParty() {
        var entry = new Entry(1L, "bank", BigDecimal.TEN);

        when(repo.findByPartyOrderById("bank"))
                .thenReturn(List.of(entry));

        assertEquals(List.of(entry), history.byParty("bank"));

        verifyNoInteractions(check);
    }

    @Test
    void verifiesUserBeforeReturningTransactions() {
        var entry = new Entry(1L, "bank", BigDecimal.TEN);

        when(repo.findByUserIdOrderById(1L))
                .thenReturn(List.of(entry));

        assertEquals(List.of(entry), history.byUser(1L));

        var order = inOrder(check, repo);

        order.verify(check).require(1L);
        order.verify(repo).findByUserIdOrderById(1L);
    }

    @Test
    void returnsEmptyTransactionList() {
        when(repo.findAll(Sort.by("id")))
                .thenReturn(List.of());

        assertTrue(history.all(null).isEmpty());
    }
}