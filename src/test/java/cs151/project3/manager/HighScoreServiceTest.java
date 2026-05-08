package cs151.project3.manager;

import java.io.File;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import cs151.project3.manager.model.ScoreEntry;
import cs151.project3.manager.service.HighScoreService;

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
    void loadAll_createsDefaultScoresWhenFileDoesNotExist() {
        List<ScoreEntry> all = HighScoreService.loadAll();

        assertEquals(2, all.size());

        assertTrue(all.stream().anyMatch(e ->
                e.getUsername().equals("Telvin Zhong's Clone")
                && e.getGame().equals(ScoreEntry.GAME_BLACKJACK)
                && e.getScore() == 1000));

        assertTrue(all.stream().anyMatch(e ->
                e.getUsername().equals("Telvin Zhong's Clone")
                && e.getGame().equals(ScoreEntry.GAME_SNAKE)
                && e.getScore() == 1000));
    }

    // recordScore saves a new user entry correctly
    @Test
    void recordScore_savesNewUser() {
        HighScoreService.recordScore("iris", ScoreEntry.GAME_BLACKJACK, 1500);

        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);

        assertEquals(2, top.size());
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

        assertEquals("iris", top.get(0).getUsername());
        assertEquals(2000, top.get(0).getScore());

        long irisCount = top.stream()
                .filter(e -> e.getUsername().equals("iris"))
                .count();

        assertEquals(1, irisCount);
    }


    @Test
    void recordScore_ignoresDefaultUsername() {
        HighScoreService.recordScore("default", ScoreEntry.GAME_BLACKJACK, 1000);

        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);

        assertEquals(1, top.size());
        assertEquals("Telvin Zhong's Clone", top.get(0).getUsername());
    }

    // null or blank username should also be ignored
    @Test
    void recordScore_ignoresNullOrBlankUsername() {
        HighScoreService.recordScore(null, ScoreEntry.GAME_BLACKJACK, 500);
        HighScoreService.recordScore("   ", ScoreEntry.GAME_BLACKJACK, 500);

        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);

        assertEquals(1, top.size());
        assertEquals("Telvin Zhong's Clone", top.get(0).getUsername());
    }

    // getTopScores should return results sorted highest to lowest
    @Test
    void getTopScores_sortedHighestToLowest() {
        HighScoreService.recordScore("alice", ScoreEntry.GAME_BLACKJACK, 1500);
        HighScoreService.recordScore("bob", ScoreEntry.GAME_BLACKJACK, 3000);
        HighScoreService.recordScore("carol", ScoreEntry.GAME_BLACKJACK, 2200);

        List<ScoreEntry> top = HighScoreService.getTopScores(ScoreEntry.GAME_BLACKJACK, 5);

        assertEquals("bob", top.get(0).getUsername());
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

        assertEquals(2, bj.size());
        assertEquals(1500, bj.get(0).getScore());

        assertEquals(2, sn.size());
        assertTrue(sn.stream().anyMatch(e ->
                e.getUsername().equals("iris") && e.getScore() == 42));
    }
}