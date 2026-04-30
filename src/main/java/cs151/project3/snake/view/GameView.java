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

public class GameView {

    private final StackPane root;
    private final Canvas canvas;

    // UI components
    private final VBox overlay;
    private final HBox hud;

    private final Label scoreLabel;
    private final Label highScoreLabel;
    private final Label gameOverLabel;
    private final Label pauseLabel;

    private final Button restartButton;

    public GameView(int cols, int rows) {

        canvas = new Canvas(cols * 20, rows * 20);

        // HUD
        scoreLabel = new Label("Score: 0");
        highScoreLabel = new Label("High Score: 0");

        scoreLabel.setStyle("-fx-text-fill: black;");
        highScoreLabel.setStyle("-fx-text-fill: black;");

        hud = new HBox(20, scoreLabel, highScoreLabel);
        hud.setStyle("-fx-padding: 10;");
        hud.setAlignment(Pos.TOP_LEFT);

        // Overlay
        gameOverLabel = new Label();
        gameOverLabel.setStyle("-fx-text-fill: black; -fx-font-size: 24px;");

        pauseLabel = new Label("PAUSED\nPress ESC to resume");
        pauseLabel.setStyle("-fx-text-fill: black; -fx-font-size: 28px; -fx-font-weight: bold;");
        pauseLabel.setVisible(false);

        restartButton = new Button("Restart");

        overlay = new VBox(15, gameOverLabel, pauseLabel, restartButton);
        overlay.setAlignment(Pos.TOP_LEFT);
        overlay.setStyle("-fx-padding: 20;");
        overlay.setVisible(false);

        // Root Layouts
        root = new StackPane(canvas, hud, overlay);

        StackPane.setAlignment(hud, Pos.TOP_LEFT);

        // Outside background color
        root.setStyle("-fx-background-color: lightgray;");

        overlay.toFront();

        root.setFocusTraversable(true);
        canvas.setFocusTraversable(false);
    }

    // Rendering zone
    public void render(SnakeEngine engine) {

        GraphicsContext gc = canvas.getGraphicsContext2D();

        double w = canvas.getWidth();
        double h = canvas.getHeight();

        // Outside play zone
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, w, h);

        // Play Zone
        gc.setFill(Color.WHITE);
        gc.fillRect(20, 20, w - 40, h - 40);

        // Snake
        gc.setFill(Color.LIMEGREEN);
        for (Position p : engine.getSnake().getBody()) {
            gc.fillRect(p.getX() * 20, p.getY() * 20, 20, 20);
        }

        // Food
        gc.setFill(Color.RED);
        Position food = engine.getFood().getPosition();
        gc.fillRect(food.getX() * 20, food.getY() * 20, 20, 20);
    }

    // Score updating
    public void updateScores(int score, int highScore) {
        scoreLabel.setText("Score: " + score);
        highScoreLabel.setText("High Score: " + highScore);
    }

    // game over
    public void showGameOver(int score) {
        gameOverLabel.setText("Game Over! Score: " + score);
        overlay.setVisible(true);
        pauseLabel.setVisible(false);
    }

    public void hideGameOver() {
        overlay.setVisible(false);
    }

    // Pause
    public void showPause() {
        overlay.setVisible(true);
        pauseLabel.setVisible(true);
    }

    public void hidePause() {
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



