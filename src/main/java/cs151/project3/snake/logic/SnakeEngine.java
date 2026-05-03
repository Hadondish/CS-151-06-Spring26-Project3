package cs151.project3.snake.logic;

import cs151.project3.persistence.FileManager;
import cs151.project3.snake.interfaces.Updatable;
import cs151.project3.snake.model.Direction;
import cs151.project3.snake.model.Food;
import cs151.project3.snake.model.Position;
import cs151.project3.snake.model.Snake;
import cs151.project3.snake.model.Wall;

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

    public SnakeEngine(int width, int height) {
        this.width = width;
        this.height = height;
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

        highScore = FileManager.loadHighScore();
    }

    @Override
    public void update() {

        if (paused || gameOver) return;

        Position nextHead = snake.getHead().move(snake.getDirection());

        // Wall + self collision
        if (wall.isCollision(nextHead) || snake.getBody().contains(nextHead)) {
            gameOver = true;
            return;
        }

        boolean ateFood = nextHead.equals(food.getPosition());

        snake.move(ateFood);

        if (ateFood) {
            score++;

            if (score > highScore) {
                highScore = score;
                FileManager.saveHighScore(highScore);
            }

            food.respawn(width, height, snake.getBody());
        }
    }

    // Pause inputs guard for direction
    public void changeDirection(Direction dir) {
        if (paused || gameOver) return; // Block directions from user when paused
        snake.changeDirection(dir);
    }

    public void togglePause() {
        paused = !paused;
    }

    public void restart() {
        initGame();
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