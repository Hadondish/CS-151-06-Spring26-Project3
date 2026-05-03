package cs151.project3.snake.view;

import java.util.List;

import cs151.project3.snake.logic.SnakeEngine;
import cs151.project3.snake.model.Direction;
import cs151.project3.snake.model.Position;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class GameView {

    private static final int TILE_SIZE = 20;

    private final StackPane root;
    private final Canvas canvas;

    private final Label scoreLabel;
    private final Label highScoreLabel;
    private final Label pauseLabel;
    private final Label gameOverLabel;

    private final Button restartButton;
    private final Button themeToggle;

    private boolean darkMode = false;

    public GameView(int cols, int rows) {

        canvas = new Canvas(cols * TILE_SIZE, rows * TILE_SIZE);

        // Root
        root = new StackPane();
        root.setStyle("-fx-background-color: lightgray;");

        // Labels
        scoreLabel = new Label("Score: 0");
        highScoreLabel = new Label("High Score: 0");
        pauseLabel = new Label("");
        gameOverLabel = new Label("");

        scoreLabel.setStyle("-fx-text-fill: black;");
        highScoreLabel.setStyle("-fx-text-fill: black;");
        pauseLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
        gameOverLabel.setStyle("-fx-text-fill: red; -fx-font-size: 18px; -fx-font-weight: bold;");

        // Buttons
        restartButton = new Button("Restart");
        themeToggle = new Button("Dark Mode");

        restartButton.setFocusTraversable(false);
        themeToggle.setFocusTraversable(false);

        restartButton.setStyle(
                "-fx-background-color: orange;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 16px;" +
                "-fx-font-weight: bold;" +
                "-fx-padding: 8 16 8 16;" +
                "-fx-background-radius: 8;"
        );

        themeToggle.setStyle(
                "-fx-background-color: gray;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 6 12 6 12;"
        );

        // Dark and Light Mode switch on setOnAction
        themeToggle.setOnAction(e -> {
            darkMode = !darkMode;
            themeToggle.setText(darkMode ? "Light Mode" : "Dark Mode");

            // background
            root.setStyle(darkMode
                    ? "-fx-background-color: #1e1e1e;"
                    : "-fx-background-color: lightgray;"
            );

            // Text for dark mode and light mode
            String textColor = darkMode ? "white" : "black";

            scoreLabel.setStyle("-fx-text-fill: " + textColor + ";");
            highScoreLabel.setStyle("-fx-text-fill: " + textColor + ";");

            // Alerts
            pauseLabel.setStyle("-fx-text-fill: red; -fx-font-size: 14px;");
            gameOverLabel.setStyle("-fx-text-fill: red; -fx-font-size: 18px; -fx-font-weight: bold;");
        });

        // HUD
        VBox hud = new VBox(5,
                gameOverLabel,
                pauseLabel,
                scoreLabel,
                highScoreLabel,
                restartButton,
                themeToggle
        );

        hud.setAlignment(Pos.TOP_LEFT);
        hud.setStyle("-fx-padding: 10;");

        root.getChildren().addAll(canvas, hud);
        StackPane.setAlignment(hud, Pos.TOP_LEFT);
    }

    // Rendering
    public void render(SnakeEngine engine) {

        GraphicsContext gc = canvas.getGraphicsContext2D();

        // Background
        gc.setFill(darkMode ? Color.web("#2b2b2b") : Color.WHITE);
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Grid
        gc.setStroke(darkMode
                ? Color.rgb(255, 255, 255, 0.08)
                : Color.rgb(0, 0, 0, 0.05)
        );

        gc.setLineWidth(0.5);

        for (int x = 0; x <= canvas.getWidth(); x += 20) {
            gc.strokeLine(x, 0, x, canvas.getHeight());
        }

        for (int y = 0; y <= canvas.getHeight(); y += 20) {
            gc.strokeLine(0, y, canvas.getWidth(), y);
        }

        // Snake
        List<Position> body = engine.getSnake().getBody();
        Direction dir = engine.getSnake().getDirection();

        int i = 0;

        for (Position p : body) {

            int x = p.getX() * 20;
            int y = p.getY() * 20;

            if (i == 0) {

                gc.setFill(darkMode ? Color.web("#00cc66") : Color.DARKGREEN);
                gc.fillRoundRect(x + 1, y + 1, 18, 18, 6, 6);

                gc.setFill(Color.BLACK);

                switch (dir) {
                    case UP -> {
                        gc.fillOval(x + 5, y + 4, 3, 3);
                        gc.fillOval(x + 12, y + 4, 3, 3);
                    }
                    case DOWN -> {
                        gc.fillOval(x + 5, y + 12, 3, 3);
                        gc.fillOval(x + 12, y + 12, 3, 3);
                    }
                    case LEFT -> {
                        gc.fillOval(x + 4, y + 5, 3, 3);
                        gc.fillOval(x + 4, y + 12, 3, 3);
                    }
                    case RIGHT -> {
                        gc.fillOval(x + 12, y + 5, 3, 3);
                        gc.fillOval(x + 12, y + 12, 3, 3);
                    }
                }

            } else {

                gc.setFill(darkMode ? Color.web("#00ff88") : Color.LIMEGREEN);
                gc.fillRoundRect(x + 1, y + 1, 18, 18, 6, 6);
            }

            i++;
        }

        // Food (Apple)
        Position food = engine.getFood().getPosition();

        int fx = food.getX() * 20;
        int fy = food.getY() * 20;

        gc.setFill(Color.CRIMSON);
        gc.fillOval(fx + 2, fy + 2, 16, 16);

        gc.setFill(Color.PINK);
        gc.fillOval(fx + 6, fy + 5, 4, 4);

        // Wall Border Color
        gc.setStroke(Color.SADDLEBROWN);
        gc.setLineWidth(4);
        gc.strokeRect(2, 2, canvas.getWidth() - 4, canvas.getHeight() - 4);

        if (engine.isGameOver()) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(3);
            gc.strokeRect(1, 1, canvas.getWidth() - 2, canvas.getHeight() - 2);
        }
    }

    // HUD methods
    public void updateScores(int score, int highScore) {
        scoreLabel.setText("Score: " + score);
        highScoreLabel.setText("High Score: " + highScore);
    }

    public void updatePause(boolean paused) {
        pauseLabel.setText(paused ? "PAUSED" : "");
    }

    public void showGameOver(int score) {
        gameOverLabel.setText("GAME OVER — Score: " + score);
    }

    public void clearGameOver() {
        gameOverLabel.setText("");
    }

    public void setRestartHandler(Runnable handler) {
        restartButton.setOnAction(e -> handler.run());
    }

    public StackPane getRoot() {
        return root;
    }

    // Testing Getters
    public String getScoreText() {
        return scoreLabel.getText();
    }

    public String getPauseText() {
        return pauseLabel.getText();
    }

    public String getGameOverText() {
        return gameOverLabel.getText();
    }

    public Button getRestartButton() {
        return restartButton;
    }
}