package cs151.project3.snake.model;


public class Position {


   private int x;
   private int y;


   public Position(int x, int y) {
       this.x = x;
       this.y = y;
   }


   public Position move(Direction dir) {
       switch (dir) {
           case UP: return new Position(x, y - 1);
           case DOWN: return new Position(x, y + 1);
           case LEFT: return new Position(x - 1, y);
           case RIGHT: return new Position(x + 1, y);
       }
       return this;
   }


   public int getX() { return x; }
   public int getY() { return y; }


   @Override
   public boolean equals(Object o) {
       if (this == o) return true;
       if (!(o instanceof Position)) return false;


       Position p = (Position) o;
       return x == p.x && y == p.y;
   }


   @Override
   public int hashCode() {
       return x * 31 + y;
   }
}
