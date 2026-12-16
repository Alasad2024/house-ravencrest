package de.ravencrest.banking.user;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.*;

class PlayerTest {

  @Test
  void trimsNamesAndRejectsBadRename() {
    var player = new Player(" Ada ", "Lovelace");
    assertEquals("Ada", player.firstName());
    for (String bad : Arrays.asList(null, " ", "x".repeat(81), "abc\nxyz"))
      assertThrows(IllegalArgumentException.class, () -> player.rename("Other", bad));
    assertEquals("Ada", player.firstName());
    assertDoesNotThrow(() -> player.rename("Ä".repeat(80), "Naji"));
  }
}
