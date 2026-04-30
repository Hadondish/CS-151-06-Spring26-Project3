package cs151.project3.snake.interfaces;


import cs151.project3.snake.model.Position;


public interface Collidable {
   boolean collidesWith(Position p);
}
