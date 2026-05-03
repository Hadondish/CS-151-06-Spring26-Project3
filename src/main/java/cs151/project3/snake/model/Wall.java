package cs151.project3.snake.model;
// Kevin Tran
// Wall
public class Wall {

    private final int width;
    private final int height;

    public Wall(int width, int height) {
        this.width = width;
        this.height = height;
    }

    // Grid-based collision (0 → width-1, 0 → height-1)
    public boolean isCollision(Position p) {
        return p.getX() < 0 || p.getY() < 0 ||
               p.getX() >= width || p.getY() >= height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }
}
