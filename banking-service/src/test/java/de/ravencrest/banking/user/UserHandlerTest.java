package de.ravencrest.banking.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class UserHandlerTest {

  PlayerRepository repo = mock(PlayerRepository.class);
  UserHandler handler = new UserHandler(repo);

  @Test
  void unknown() {
    assertThrows(NoSuchElementException.class, () -> handler.get(8L));
  }

  @Test
  void renameAndClose() {
    var player = new Player("Ada", "Naji");
    when(repo.findByIdAndClosedFalse(1L)).thenReturn(Optional.of(player));
    assertEquals("Eva", handler.update(1L, "Eva", "Naji").firstName());
    assertSame(player, handler.delete(1L));
    assertThrows(IllegalArgumentException.class, () -> player.rename("A", "B"));
  }

  @Test
  void createsAndListsActivePlayers() {
    when(repo.save(any())).thenAnswer(i -> i.getArgument(0));
    var p = handler.create("Ada", "L");
    when(repo.findByClosedFalseOrderById()).thenReturn(List.of(p));
    assertEquals("Ada", handler.all().getFirst().firstName());
  }
}
