package cs151.project3.snake.controller;

import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

import cs151.project3.snake.logic.SnakeEngine;
import cs151.project3.snake.model.Direction;
import cs151.project3.snake.view.GameView;


// Kevin Tran
// This controls the snake game components
public class SnakeGameController {

    private final SnakeEngine engine;
    private final GameView view;

    private long last = 0;
    private final long SPEED = 150_000_000;

    private AnimationTimer timer;

    public SnakeGameController(SnakeEngine e, GameView v) {
        this.engine = e;
        this.view = v;

        // restart
        view.setRestartHandler(this::restartGame);
    }

    // Start game
    public void start() {

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {

                if (now - last > SPEED) {

                    engine.update();

                    // game over
                    if (engine.isGameOver()) {
                        view.showGameOver(engine.getScore());
                        stop();
                        return;
                    }

                    // Renders game
                    view.render(engine);

                    // Score UI
                    view.updateScores(engine.getScore(), engine.getHighScore());

                    last = now;
                }
            }
        };

        timer.start();
    }

    // Input Handling
    public void changeDirection(KeyCode code) {
        switch (code) {
            case UP -> engine.changeDirection(Direction.UP);
            case DOWN -> engine.changeDirection(Direction.DOWN);
            case LEFT -> engine.changeDirection(Direction.LEFT);
            case RIGHT -> engine.changeDirection(Direction.RIGHT);
            case ESCAPE -> engine.togglePause();
            case R -> restartGame();
        }
    }

    // Game Restart
    private void restartGame() {

        engine.restart();
        view.hideGameOver();

        if (timer != null) {
            timer.stop();
        }

        start();
    }
}

