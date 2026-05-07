package cs151.project3.manager;

import cs151.project3.manager.model.ScoreEntry;
import cs151.project3.manager.service.HighScoreService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class HighScoreServiceTest {

    // delete the scores file before and after each test so tests don't bleed into each other
    @BeforeEach
    void setUp() {
        new File("high_scores.txt").delete();
    }

    @AfterEach
    void tearDown() {
        new File("high_scores.txt").delete();
    }

    // loadAll returns empty list when file does not exist
    @Test
    void loadAll_returnsEmptyWhenFileDoesNotExist() {
        List<ScoreEntry> all = HighScoreService.loadAll();
        assertTrue(all.isEmpty());
    }

    // recordScore saves a new user entry correctly
    @Test
    void recordScore_savesNewUser() {
        HighScoreService.recordScore("iris", ScoreEntry.GAME_BLACKJACK, 1500);
        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);
        assertEquals(1, top.size());
        assertEquals("iris", top.get(0).getUsername());
        assertEquals(1500, top.get(0).getScore());
    }

    // recordScore should NOT update if the new score is lower than the current best
    @Test
    void recordScore_doesNotUpdateIfScoreIsLower() {
        HighScoreService.recordScore("iris", ScoreEntry.GAME_BLACKJACK, 1500);
        HighScoreService.recordScore("iris", ScoreEntry.GAME_BLACKJACK, 900);
        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);
        assertEquals(1500, top.get(0).getScore());
    }

    // recordScore should update if the new score beats the current best
    @Test
    void recordScore_updatesWhenScoreIsHigher() {
        HighScoreService.recordScore("iris", ScoreEntry.GAME_BLACKJACK, 1500);
        HighScoreService.recordScore("iris", ScoreEntry.GAME_BLACKJACK, 2000);
        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);
        assertEquals(1, top.size()); // still only one entry for iris
        assertEquals(2000, top.get(0).getScore());
    }

    // "default" username should be silently ignored
    @Test
    void recordScore_ignoresDefaultUsername() {
        HighScoreService.recordScore("default", ScoreEntry.GAME_BLACKJACK, 1000);
        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);
        assertTrue(top.isEmpty());
    }

    // null or blank username should also be ignored
    @Test
    void recordScore_ignoresNullOrBlankUsername() {
        HighScoreService.recordScore(null, ScoreEntry.GAME_BLACKJACK, 500);
        HighScoreService.recordScore("   ", ScoreEntry.GAME_BLACKJACK, 500);
        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);
        assertTrue(top.isEmpty());
    }

    // getTopScores should return results sorted highest to lowest
    @Test
    void getTopScores_sortedHighestToLowest() {
        HighScoreService.recordScore("alice", ScoreEntry.GAME_BLACKJACK, 500);
        HighScoreService.recordScore("bob",   ScoreEntry.GAME_BLACKJACK, 2000);
        HighScoreService.recordScore("carol", ScoreEntry.GAME_BLACKJACK, 1200);

        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);
        assertEquals("bob",   top.get(0).getUsername());
        assertEquals("carol", top.get(1).getUsername());
        assertEquals("alice", top.get(2).getUsername());
    }

    // getTopScores should not return more than the requested limit
    @Test
    void getTopScores_respectsLimit() {
        HighScoreService.recordScore("a", ScoreEntry.GAME_BLACKJACK, 100);
        HighScoreService.recordScore("b", ScoreEntry.GAME_BLACKJACK, 200);
        HighScoreService.recordScore("c", ScoreEntry.GAME_BLACKJACK, 300);
        HighScoreService.recordScore("d", ScoreEntry.GAME_BLACKJACK, 400);
        HighScoreService.recordScore("e", ScoreEntry.GAME_BLACKJACK, 500);
        HighScoreService.recordScore("f", ScoreEntry.GAME_BLACKJACK, 600);

        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);
        assertEquals(5, top.size());
    }

    // blackjack and snake scores should not mix with each other
    @Test
    void getTopScores_separatesGameTypes() {
        HighScoreService.recordScore("iris", ScoreEntry.GAME_BLACKJACK, 1500);
        HighScoreService.recordScore("iris", ScoreEntry.GAME_SNAKE, 42);

        List<ScoreEntry> bj = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);
        List<ScoreEntry> sn = HighScoreService.getTopScores(ScoreEntry.GAME_SNAKE, 5);

        assertEquals(1, bj.size());
        assertEquals(1500, bj.get(0).getScore());
        assertEquals(1, sn.size());
        assertEquals(42, sn.get(0).getScore());
    }
}