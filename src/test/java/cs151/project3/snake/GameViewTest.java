package cs151.project3.snake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import cs151.project3.snake.view.GameView;
import javafx.application.Platform;

public class GameViewTest {

    @BeforeAll
    static void initJavaFX() {
        // JUnit tests
        Platform.startup(() -> {});
    }

    @Test
    void testScoreUpdates() {
        GameView view = new GameView(10, 10);

        view.updateScores(5, 10);

        assertEquals("Score: 5", view.getScoreText());
    }

    @Test
    void testPauseText() {
        GameView view = new GameView(10, 10);

        view.updatePause(true);

        assertEquals("PAUSED", view.getPauseText());
    }

    @Test
    void testPauseClears() {
        GameView view = new GameView(10, 10);

        view.updatePause(true);
        view.updatePause(false);

        assertEquals("", view.getPauseText());
    }

    @Test
    void testGameOverText() {
        GameView view = new GameView(10, 10);

        view.showGameOver(7);

        assertTrue(view.getGameOverText().contains("GAME OVER"));
        assertTrue(view.getGameOverText().contains("7"));
    }

    @Test
    void testClearGameOver() {
        GameView view = new GameView(10, 10);

        view.showGameOver(7);
        view.clearGameOver();

        assertEquals("", view.getGameOverText());
    }

    @Test
    void testRestartHandlerRuns() {
        GameView view = new GameView(10, 10);

        final boolean[] called = {false};

        view.setRestartHandler(() -> called[0] = true);

        view.getRestartButton().fire();

        assertTrue(called[0]);
    }
}