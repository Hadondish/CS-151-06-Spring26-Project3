package cs151.project3.snake.logic;

import cs151.project3.manager.model.ScoreEntry;
import cs151.project3.manager.service.HighScoreService;
import cs151.project3.snake.interfaces.Updatable;
import cs151.project3.snake.model.Direction;
import cs151.project3.snake.model.Food;
import cs151.project3.snake.model.Position;
import cs151.project3.snake.model.Snake;
import cs151.project3.snake.model.Wall;

import java.util.List;

public class SnakeEngine implements Updatable {

    private Snake snake;
    private Food food;
    private Wall wall;

    private int width;
    private int height;

    private int score = 0;
    private int highScore = 0;

    private boolean gameOver = false;
    private boolean paused = false;

    // added: track which user is playing so scores are saved per user
    private final String username;

    // keeps old constructor working (defaults to "default" user)
    public SnakeEngine(int width, int height) {
        this(width, height, "default");
    }

    // new constructor with username support
    public SnakeEngine(int width, int height, String username) {
        this.width = width;
        this.height = height;
        this.username = (username == null || username.isBlank()) ? "default" : username;
        initGame();
    }

    private void initGame() {

        Position start = new Position(width / 2, height / 2);
        snake = new Snake(start, Direction.UP);

        food = new Food(width, height, snake.getBody());

        wall = new Wall(width, height);

        score = 0;
        gameOver = false;
        paused = false;

        // changed: load this user's best Snake score instead of a global one
        highScore = loadCurrentUserBest();
    }

    @Override
    public void update() {

        if (paused || gameOver) return;

        Position nextHead = snake.getHead().move(snake.getDirection());

        // Wall + self collision
        if (wall.isCollision(nextHead) || snake.getBody().contains(nextHead)) {
            gameOver = true;

            // save only real users, not the fallback "default" user
            if (!username.equals("default")) {
                HighScoreService.recordScore(username, ScoreEntry.GAME_SNAKE, score);
            }

            return;
        }

        boolean ateFood = nextHead.equals(food.getPosition());

        snake.move(ateFood);

        if (ateFood) {
            score++;

            if (score > highScore) {
                highScore = score;

                // save only real users, not the fallback "default" user
                if (!username.equals("default")) {
                    HighScoreService.recordScore(username, ScoreEntry.GAME_SNAKE, highScore);
                }
            }

            food.respawn(width, height, snake.getBody());
        }
    }

    // Pause inputs guard for direction
    public void changeDirection(Direction dir) {
        if (paused || gameOver) return;
        snake.changeDirection(dir);
    }

    public void togglePause() {
        paused = !paused;
    }

    public void restart() {
        initGame();
    }

    // added: find this user's best Snake score from all saved scores
    private int loadCurrentUserBest() {
        List<ScoreEntry> all = HighScoreService.loadAll();
        int best = 0;

        for (ScoreEntry e : all) {
            if (e.getGame().equals(ScoreEntry.GAME_SNAKE)
                    && e.getUsername().equals(username)) {
                if (e.getScore() > best) best = e.getScore();
            }
        }

        return best;
    }

    // Getters
    public Snake getSnake() {
        return snake;
    }

    public Food getFood() {
        return food;
    }

    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isPaused() {
        return paused;
    }
}