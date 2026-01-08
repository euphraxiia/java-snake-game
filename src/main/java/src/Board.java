package src;

import java.awt.Point;

// Represents the game board as a grid with fixed dimensions
public class Board {
    private final int width;
    private final int height;

    public Board(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    // Checks if a point is within the board boundaries
    public boolean isValidPosition(Point pos) {
        return pos.x >= 0 && pos.x < width && pos.y >= 0 && pos.y < height;
    }

    // Checks if a point is outside the board (collision with wall)
    public boolean isWallCollision(Point pos) {
        return !isValidPosition(pos);
    }
}

