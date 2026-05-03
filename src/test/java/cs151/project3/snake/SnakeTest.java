package cs151.project3.snake;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import cs151.project3.snake.model.Direction;
import cs151.project3.snake.model.Position;
import cs151.project3.snake.model.Snake;

public class SnakeTest {

    @Test
    void testSnakeMovesUp() {
        Snake snake = new Snake(new Position(5, 5), Direction.UP);

        snake.move(false);

        assertEquals(5, snake.getHead().getX());
        assertEquals(4, snake.getHead().getY());
    }

    @Test
    void testSnakeCannotReverse() {
        Snake snake = new Snake(new Position(5, 5), Direction.UP);

        // Check for correct movement
        snake.changeDirection(Direction.DOWN); 

        assertEquals(Direction.UP, snake.getDirection());
    }
}