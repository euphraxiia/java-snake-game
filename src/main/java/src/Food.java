package src;

import java.awt.Point;
import java.util.Random;

// Represents food that spawns randomly on the board
public class Food {
    private Point position;
    private Random random;

    public Food() {
        this.random = new Random();
        this.position = new Point(0, 0);
    }

    public Point getPosition() {
        return position;
    }

    // Spawns food at a random valid position that doesn't overlap with the snake or other foods
    public void spawn(Board board, Snake snake, java.util.List<Food> otherFoods) {
        int attempts = 0;
        Point newPos = null;
        boolean valid;
        do {
            int x = random.nextInt(board.getWidth());
            int y = random.nextInt(board.getHeight());
            newPos = new Point(x, y);
            
            valid = board.isValidPosition(newPos) && !snake.contains(newPos);
            if (valid && otherFoods != null) {
                for (Food food : otherFoods) {
                    if (food != this && food.getPosition() != null) {
                        Point foodPos = food.getPosition();
                        if (foodPos.x == newPos.x && foodPos.y == newPos.y) {
                            valid = false;
                            break;
                        }
                    }
                }
            }
            attempts++;
        } while (!valid && attempts < 1000);

        if (valid && newPos != null && board.isValidPosition(newPos)) {
            this.position = newPos;
        } else {
            this.position = new Point(0, 0);
        }
    }

    public void spawn(Board board, Snake snake) {
        spawn(board, snake, null);
    }
}

