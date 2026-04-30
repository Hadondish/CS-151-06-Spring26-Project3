package cs151.project3.snake.model;


public class Wall {


   private int width;
   private int height;


   public Wall(int width, int height) {
       this.width = width;
       this.height = height;
   }


   public boolean isCollision(Position p) {
       return p.getX() < 0 || p.getY() < 0 ||
              p.getX() >= width || p.getY() >= height;
   }
}

