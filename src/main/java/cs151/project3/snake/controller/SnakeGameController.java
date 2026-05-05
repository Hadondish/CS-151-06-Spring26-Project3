
package cs151.project3.snake.controller;

import javafx.animation.AnimationTimer;
import javafx.scene.input.KeyCode;

import cs151.project3.snake.logic.SnakeEngine;
import cs151.project3.snake.model.Direction;
import cs151.project3.snake.view.GameView;
import cs151.project3.utils.AudioManager;

public class SnakeGameController {

    private final SnakeEngine engine;
    private final GameView view;

    private long last = 0;
    private final long SPEED = 150_000_000;

    private AnimationTimer timer;

    public SnakeGameController(SnakeEngine e, GameView v) {
        this.engine = e;
        this.view = v;

        view.setRestartHandler(this::restartGame);
    }

    // Starting loop for program
    public void start() {

        // Snake Game Music

        AudioManager.playLoop("/audio/snake_game_piano_leberch.mp3");

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {

                if (last == 0) {
                    last = now;
                    return;
                }

                long delta = now - last;

                if (delta >= SPEED) {

                    if (!engine.isPaused()) {
                        engine.update();
                    }

                    if (engine.isGameOver()) {

                        view.render(engine);
                        view.updateScores(engine.getScore(), engine.getHighScore());

                        view.showGameOver(engine.getScore());

                        stop();
                        return;
                    }

                    view.render(engine);
                    view.updateScores(engine.getScore(), engine.getHighScore());

                    last = now;
                }
            }
        };

        timer.start();
    }

    // Keyboard inputs
    public void changeDirection(KeyCode code) {
        switch (code) {

            case UP -> engine.changeDirection(Direction.UP);
            case DOWN -> engine.changeDirection(Direction.DOWN);
            case LEFT -> engine.changeDirection(Direction.LEFT);
            case RIGHT -> engine.changeDirection(Direction.RIGHT);

            case ESCAPE -> {
                engine.togglePause();
                view.updatePause(engine.isPaused());
            }

            case R -> restartGame();
        }
    }

    // Restart functionality
    private void restartGame() {

        engine.restart();

        view.clearGameOver();
        view.updatePause(false);

        if (timer != null) {
            timer.stop();
        }

        last = 0;

        start();
    }
}
