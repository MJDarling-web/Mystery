package entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GamePlayerTest {

    @Test
    void acceptsNotesUpToTheSupportedLimit() {
        GamePlayer player = new GamePlayer();
        String notes = "x".repeat(GamePlayer.MAX_NOTES_LENGTH);

        player.setNotes(notes);

        assertEquals(notes, player.getNotes());
    }

    @Test
    void rejectsMissingOrOverlongNotes() {
        GamePlayer player = new GamePlayer();

        assertThrows(IllegalArgumentException.class, () -> player.setNotes(null));
        assertThrows(IllegalArgumentException.class,
                () -> player.setNotes("x".repeat(GamePlayer.MAX_NOTES_LENGTH + 1)));
    }
}
