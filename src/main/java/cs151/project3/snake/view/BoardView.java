package cs151.project3.snake.view;

import cs151.project3.snake.logic.SnakeEngine;
import cs151.project3.snake.model.Position;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

import java.util.List;

public class BoardView {

    private static final int TILE_SIZE = 20;

    public void render(Canvas canvas, SnakeEngine engine) {
        GraphicsContext gc = canvas.getGraphicsContext2D();

        double w = canvas.getWidth();
        double h = canvas.getHeight();

        // Board background
        gc.setFill(Color.web("#111111"));
        gc.fillRect(0, 0, w, h);

        // Inner play area
        gc.setFill(Color.web("#1b1b1b"));
        gc.fillRect(0, 0, w, h);

        // Grid
        drawGrid(gc, w, h);

        // Food
        drawFood(gc, engine.getFood().getPosition());

        // Snake
        drawSnake(gc, engine.getSnake().getBody());

        // Border
        gc.setStroke(Color.web("#666666"));
        gc.setLineWidth(3);
        gc.strokeRect(0, 0, w, h);
    }

    private void drawGrid(GraphicsContext gc, double w, double h) {
        gc.setStroke(Color.web("#2a2a2a"));
        gc.setLineWidth(1);

        for (int x = 0; x <= w; x += TILE_SIZE) {
            gc.strokeLine(x, 0, x, h);
        }

        for (int y = 0; y <= h; y += TILE_SIZE) {
            gc.strokeLine(0, y, w, y);
        }
    }

    private void drawSnake(GraphicsContext gc, List<Position> body) {
        for (int i = 0; i < body.size(); i++) {
            Position p = body.get(i);

            double x = p.getX() * TILE_SIZE;
            double y = p.getY() * TILE_SIZE;

            if (i == 0) {
                // Head
                gc.setFill(Color.web("#39d353"));
                gc.fillRoundRect(x + 2, y + 2, TILE_SIZE - 4, TILE_SIZE - 4, 8, 8);

                gc.setStroke(Color.web("#1f7a2e"));
                gc.setLineWidth(2);
                gc.strokeRoundRect(x + 2, y + 2, TILE_SIZE - 4, TILE_SIZE - 4, 8, 8);

                // Eyes
                gc.setFill(Color.BLACK);
                gc.fillOval(x + 5, y + 5, 3, 3);
                gc.fillOval(x + 12, y + 5, 3, 3);
            } else {
                // Body
                gc.setFill(Color.web("#2ea043"));
                gc.fillRoundRect(x + 3, y + 3, TILE_SIZE - 6, TILE_SIZE - 6, 6, 6);

                gc.setStroke(Color.web("#1f7a2e"));
                gc.setLineWidth(1.5);
                gc.strokeRoundRect(x + 3, y + 3, TILE_SIZE - 6, TILE_SIZE - 6, 6, 6);
            }
        }
    }

    private void drawFood(GraphicsContext gc, Position food) {
        double x = food.getX() * TILE_SIZE;
        double y = food.getY() * TILE_SIZE;

        // Apple
        gc.setFill(Color.web("#ff4d4d"));
        gc.fillOval(x + 3, y + 4, TILE_SIZE - 6, TILE_SIZE - 6);

        // Shine
        gc.setFill(Color.web("#ff9a9a"));
        gc.fillOval(x + 6, y + 6, 4, 4);

        // Stem
        gc.setStroke(Color.web("#5c3b1e"));
        gc.setLineWidth(2);
        gc.strokeLine(x + 10, y + 3, x + 10, y);

        // Leaf
        gc.setFill(Color.web("#4caf50"));
        gc.fillOval(x + 11, y + 1, 5, 3);
    }
}