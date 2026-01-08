package src;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.Deque;

// Represents the snake using a deque for efficient head/tail operations
public class Snake {
    private final Deque<Point> body;
    private Direction currentDirection;
    private boolean shouldGrow;

    public Snake(Point startPosition, Direction initialDirection) {
        this.body = new ArrayDeque<>();
        this.body.addFirst(startPosition);
        this.currentDirection = initialDirection;
        this.shouldGrow = false;
    }

    public Deque<Point> getBody() {
        return body;
    }

    public Point getHead() {
        return body.getFirst();
    }

    public Direction getCurrentDirection() {
        return currentDirection;
    }

    // Changes direction if the new direction is valid (not opposite to current)
    public void changeDirection(Direction newDirection) {
        if (newDirection != null && !currentDirection.isOpposite(newDirection)) {
            currentDirection = newDirection;
        }
    }

    // Marks the snake to grow on the next move
    public void markForGrowth() {
        shouldGrow = true;
    }

    // Moves the snake one step in the current direction
    public Point move() {
        Point head = getHead();
        Point newHead = new Point(head);

        switch (currentDirection) {
            case UP -> newHead.y--;
            case DOWN -> newHead.y++;
            case LEFT -> newHead.x--;
            case RIGHT -> newHead.x++;
        }

        body.addFirst(newHead);

        if (shouldGrow) {
            shouldGrow = false;
        } else {
            body.removeLast();
        }

        return newHead;
    }

    // Checks if the head collides with any body segment
    public boolean checkSelfCollision() {
        Point head = getHead();
        int count = 0;
        for (Point segment : body) {
            if (segment.equals(head)) {
                count++;
            }
        }
        return count > 1;
    }

    // Checks if a point overlaps with any part of the snake
    public boolean contains(Point pos) {
        return body.contains(pos);
    }

    public int getLength() {
        return body.size();
    }
}

