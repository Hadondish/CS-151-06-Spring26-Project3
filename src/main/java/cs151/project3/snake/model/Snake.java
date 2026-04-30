package cs151.project3.snake.model;


import cs151.project3.snake.interfaces.Collidable;


import java.util.LinkedList;


public class Snake implements Collidable {


   private LinkedList<Position> body = new LinkedList<>();
   private Direction direction;


   public Snake(Position start, Direction dir) {
       body.add(start);
       this.direction = dir;
   }


   public void move(boolean grow) {


       Position newHead = body.getFirst().move(direction);
       body.addFirst(newHead);


       if (!grow) {
           body.removeLast();
       }
   }


   public Position getHead() {
       return body.getFirst();
   }


   public LinkedList<Position> getBody() {
       return body;
   }


   public void changeDirection(Direction d) {


       if ((direction == Direction.UP && d == Direction.DOWN) ||
           (direction == Direction.DOWN && d == Direction.UP) ||
           (direction == Direction.LEFT && d == Direction.RIGHT) ||
           (direction == Direction.RIGHT && d == Direction.LEFT)) {
           return;
       }


       this.direction = d;
   }


   public Direction getDirection() {
       return direction;
   }


   @Override
   public boolean collidesWith(Position p) {
       return body.contains(p);
   }
}
