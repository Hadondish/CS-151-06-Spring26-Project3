package cs151.project3.snake.view;

import cs151.project3.snake.logic.SnakeEngine;
import cs151.project3.snake.model.Position;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

public class GameView {

    private final StackPane root;
    private final Canvas canvas;

    private static final int TILE_SIZE = 20;

    // UI components
    private final VBox overlay;
    private final HBox hud;

    private final Label scoreLabel;
    private final Label highScoreLabel;
    private final Label gameOverLabel;
    private final Label pauseLabel;

    private final Button restartButton;

    public GameView(int cols, int rows) {

        canvas = new Canvas(cols * TILE_SIZE, rows * TILE_SIZE);

        // HUD
        scoreLabel = new Label("Score: 0");
        highScoreLabel = new Label("High Score: 0");

        scoreLabel.setTextFill(Color.WHITE);
        highScoreLabel.setTextFill(Color.WHITE);

        scoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        highScoreLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        hud = new HBox(30, scoreLabel, highScoreLabel);
        hud.setAlignment(Pos.TOP_CENTER);
        hud.setStyle("-fx-padding: 12;");

        // Overlay
        gameOverLabel = new Label();
        gameOverLabel.setTextFill(Color.web("#ff4d4d"));
        gameOverLabel.setFont(Font.font("Arial", FontWeight.EXTRA_BOLD, 28));

        pauseLabel = new Label("PAUSED\nPress ESC to resume");
        pauseLabel.setTextFill(Color.WHITE);
        pauseLabel.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        pauseLabel.setVisible(false);

        restartButton = new Button("Restart");
        restartButton.setStyle(
                "-fx-background-color: #39d353;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-padding: 8 18 8 18;"
        );

        restartButton.setTranslateX(-350);

        overlay = new VBox(15, gameOverLabel, pauseLabel, restartButton);
        overlay.setAlignment(Pos.TOP_CENTER);
        overlay.setMaxWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        overlay.setStyle("-fx-padding: 70 0 0 0;");
        overlay.setVisible(false);


        overlay.setAlignment(Pos.TOP_CENTER);
        overlay.setStyle("-fx-padding: 70 0 0 0;");

        // Root Layout
        root = new StackPane(canvas, hud, overlay);
        StackPane.setAlignment(hud, Pos.TOP_CENTER);
        StackPane.setAlignment(overlay, Pos.CENTER);

        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1f1f1f, #2b2b2b);");

        overlay.toFront();

        root.setFocusTraversable(true);
        canvas.setFocusTraversable(false);
    }

    // Rendering zone
    public void render(SnakeEngine engine) {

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
        gc.strokeLine(x + 10, y + 3, x + 10, y + 0);

        // Leaf
        gc.setFill(Color.web("#4caf50"));
        gc.fillOval(x + 11, y + 1, 5, 3);
    }

    // Score updating
    public void updateScores(int score, int highScore) {
        scoreLabel.setText("Score: " + score);
        highScoreLabel.setText("High Score: " + highScore);
    }

    // Game over
    public void showGameOver(int score) {
        gameOverLabel.setText("Game Over! Score: " + score);
        overlay.setVisible(true);
        gameOverLabel.setVisible(true);
        restartButton.setVisible(true);
        pauseLabel.setVisible(false);
    }

    public void hideGameOver() {
        overlay.setVisible(false);
        gameOverLabel.setVisible(false);
        restartButton.setVisible(false);
        pauseLabel.setVisible(false);
    }

    // Pause
    public void showPause() {
        overlay.setVisible(true);
        gameOverLabel.setVisible(false);
        restartButton.setVisible(false);
        pauseLabel.setVisible(true);
    }

    public void hidePause() {
        overlay.setVisible(false);
        pauseLabel.setVisible(false);
    }

    // Restart
    public void setRestartHandler(Runnable handler) {
        restartButton.setOnAction(e -> handler.run());
    }

    public StackPane getRoot() {
        return root;
    }
}





