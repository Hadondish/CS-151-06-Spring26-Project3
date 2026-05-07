package cs151.project3.manager;

import cs151.project3.manager.model.ScoreEntry;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ScoreEntryTest {

    // constructor stores all fields correctly
    @Test
    void constructor_storesAllFields() {
        ScoreEntry entry = new ScoreEntry("iris", ScoreEntry.GAME_BLACKJACK, 1500);
        assertEquals("iris", entry.getUsername());
        assertEquals(ScoreEntry.GAME_BLACKJACK, entry.getGame());
        assertEquals(1500, entry.getScore());
    }

    // game constants have the exact values the file format depends on
    @Test
    void gameConstants_haveCorrectValues() {
        assertEquals("BLACKJACK", ScoreEntry.GAME_BLACKJACK);
        assertEquals("SNAKE", ScoreEntry.GAME_SNAKE);
    }

    // two different entries with different games should not be equal
    @Test
    void differentGames_areDistinct() {
        ScoreEntry bj = new ScoreEntry("iris", ScoreEntry.GAME_BLACKJACK, 1000);
        ScoreEntry sn = new ScoreEntry("iris", ScoreEntry.GAME_SNAKE, 1000);
        assertNotEquals(bj.getGame(), sn.getGame());
    }
}