package de.ravencrest.banking.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class UserControllerTest {

  @Test
  void mapsEveryOperation() {
    var users = mock(UserHandler.class);
    var balances = mock(BalanceHandler.class);
    var api = new UserController(users, balances);
    var player = new Player("Ada", "L");
    var name = new UserController.Name("Ada", "L");
    when(users.get(1L)).thenReturn(player);
    when(users.all()).thenReturn(List.of(player));
    when(users.create("Ada", "L")).thenReturn(player);
    when(users.update(1L, "Ada", "L")).thenReturn(player);
    when(users.delete(1L)).thenReturn(player);
    when(balances.total(1L)).thenReturn(BigDecimal.ONE);
    assertEquals(api.get(1L), api.create(name));
    assertEquals(api.all().getFirst(), api.update(1L, name));
    assertEquals(BigDecimal.ONE, api.balance(1L).currentBalance());
    assertEquals(name, api.delete(1L));
  }
}
