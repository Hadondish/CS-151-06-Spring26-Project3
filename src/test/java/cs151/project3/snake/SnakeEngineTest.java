package cs151.project3.snake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import cs151.project3.snake.logic.SnakeEngine;
import cs151.project3.snake.model.Direction;

public class SnakeEngineTest {

    @Test
    void testGameOverWhenHitWall() {

        SnakeEngine engine = new SnakeEngine(10, 10);

        engine.changeDirection(Direction.UP);

        for (int i = 0; i < 20; i++) {
            engine.update();
        }

        assertTrue(engine.isGameOver());
    }

    @Test
    void testPauseStopsMovement() {

        SnakeEngine engine = new SnakeEngine(10, 10);

        engine.togglePause();

        var before = engine.getSnake().getHead();

        engine.update();

        var after = engine.getSnake().getHead();

        assertEquals(before, after);
    }
}