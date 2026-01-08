package src;

// Represents the four possible directions the snake can move
public enum Direction {
    UP, DOWN, LEFT, RIGHT;

    // Returns true if this direction is opposite to the given direction
    public boolean isOpposite(Direction other) {
        if (other == null) return false;
        return (this == UP && other == DOWN) ||
               (this == DOWN && other == UP) ||
               (this == LEFT && other == RIGHT) ||
               (this == RIGHT && other == LEFT);
    }
}

