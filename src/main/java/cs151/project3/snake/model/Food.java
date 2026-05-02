
package cs151.project3.snake.model;

import java.util.List;
import java.util.Random;

public class Food {

    private Position position;
    private Random random = new Random();

    private int width;
    private int height;

    public Food(int width, int height, List<Position> snakeBody) {
        this.width = width;
        this.height = height;
        respawn(width, height, snakeBody);
    }

    public void respawn(int width, int height, List<Position> snakeBody) {

        Position newPos;

        do {
            // Border ring so it doesn’t go inside
            int x = 1 + random.nextInt(width - 2);
            int y = 1 + random.nextInt(height - 2);

            newPos = new Position(x, y);

        } while (snakeBody.contains(newPos));

        this.position = newPos;
    }

    public Position getPosition() {
        return position;
    }
}

