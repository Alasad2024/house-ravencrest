package de.ravencrest.banking.transaction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.NoSuchElementException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class HistoryHandlerTest {

  @Test
  void verifiesOnlyUserScopedRequests() {
    var repo = mock(EntryRepository.class);
    var check = mock(UserCheck.class);
    var history = new HistoryHandler(repo, check);
    assertThrows(NoSuchElementException.class, () -> history.get(1L));
    history.all(null);
    history.all(1L);
    history.byParty("bank");
    verifyNoInteractions(check);
    history.byUser(1L);
    verify(check).require(1L);
    verify(repo, times(2)).findByUserIdOrderById(1L);
    verify(repo).findByPartyOrderById("bank");
  }
}
