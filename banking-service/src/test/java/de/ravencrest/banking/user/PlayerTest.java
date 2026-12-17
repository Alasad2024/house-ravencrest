package de.ravencrest.banking.user;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import org.junit.jupiter.api.Test;

class PlayerTest {

    @Test
    void trimsNames() {
        var player = new Player(" Ada ", " Lovelace ");

        assertEquals("Ada", player.firstName());
        assertEquals("Lovelace", player.lastName());
    }

    @Test
    void rejectsInvalidNamesAtCreation() {
        for (String bad : Arrays.asList(
                null, "", " ", "x".repeat(81), "abc\nxyz")) {

            assertThrows(IllegalArgumentException.class,
                    () -> new Player(bad, "Lovelace"));

            assertThrows(IllegalArgumentException.class,
                    () -> new Player("Ada", bad));
        }
    }

    @Test
    void invalidRenamePreservesData() {
        var player = new Player("Ada", "Lovelace");

        for (String bad : Arrays.asList(
                null, "", " ", "x".repeat(81), "abc\nxyz")) {

            assertThrows(IllegalArgumentException.class,
                    () -> player.rename(bad, "Other"));

            assertThrows(IllegalArgumentException.class,
                    () -> player.rename("Other", bad));

            assertEquals("Ada", player.firstName());
            assertEquals("Lovelace", player.lastName());
        }
    }

    @Test
    void acceptsBoundaryLengths() {
        var player = new Player("A", "B");

        assertEquals("A", player.firstName());
        assertEquals("B", player.lastName());

        String longName = "Ä".repeat(80);
        player.rename(longName, longName);

        assertEquals(longName, player.firstName());
        assertEquals(longName, player.lastName());
    }

    @Test
    void closedPlayerCannotBeRenamed() {
        var player = new Player("Ada", "Lovelace");
        player.close();

        assertThrows(IllegalArgumentException.class,
                () -> player.rename("New", "Name"));

        assertEquals("Ada", player.firstName());
        assertEquals("Lovelace", player.lastName());
    }
}