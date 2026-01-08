package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Point;
import static org.junit.jupiter.api.Assertions.*;

// Tests for Food spawning logic and position validation
class FoodTest {

    private Food food;
    private Board board;
    private Snake snake;

    @BeforeEach
    void setUp() {
        food = new Food();
        board = new Board(20, 15);
        Point startPos = new Point(10, 7);
        snake = new Snake(startPos, Direction.RIGHT);
    }

    @Test
    void testFoodSpawnsInValidGridPosition() {
        food.spawn(board, snake, null);
        Point pos = food.getPosition();
        assertTrue(board.isValidPosition(pos), "Food should spawn within board boundaries");
        assertTrue(pos.x >= 0 && pos.x < board.getWidth(), "Food X should be within width");
        assertTrue(pos.y >= 0 && pos.y < board.getHeight(), "Food Y should be within height");
    }

    @Test
    void testFoodDoesNotSpawnOnSnakeBody() {
        for (int i = 0; i < 100; i++) {
            food.spawn(board, snake, null);
            Point pos = food.getPosition();
            assertFalse(snake.contains(pos), "Food should not spawn on snake body");
        }
    }

    @Test
    void testFoodSpawnsAtDifferentPositions() {
        Point pos1 = food.getPosition();
        food.spawn(board, snake, null);
        Point pos2 = food.getPosition();
        food.spawn(board, snake, null);
        Point pos3 = food.getPosition();

        boolean allDifferent = !pos1.equals(pos2) || !pos2.equals(pos3) || !pos1.equals(pos3);
        assertTrue(allDifferent, "Food should spawn at different positions on multiple spawns");
    }

    @Test
    void testFoodRespawnAfterBeingEaten() {
        food.spawn(board, snake, null);
        Point newPos = food.getPosition();
        assertNotNull(newPos, "Food should have a position after respawn");
        assertTrue(board.isValidPosition(newPos), "Respawned food should be in valid position");
    }

    @Test
    void testFoodPositionIsAccessible() {
        food.spawn(board, snake, null);
        Point pos = food.getPosition();
        assertNotNull(pos, "Food position should not be null");
        assertTrue(pos.x >= 0, "Food X should be non-negative");
        assertTrue(pos.y >= 0, "Food Y should be non-negative");
    }

    @Test
    void testFoodSpawnsWhenSnakeIsLarge() {
        for (int i = 0; i < 10; i++) {
            snake.markForGrowth();
            snake.move();
        }
        food.spawn(board, snake, null);
        Point pos = food.getPosition();
        assertTrue(board.isValidPosition(pos), "Food should spawn even when snake is large");
        assertFalse(snake.contains(pos), "Food should not spawn on large snake body");
    }

    @Test
    void testFoodSpawnsMultipleTimes() {
        for (int i = 0; i < 50; i++) {
            food.spawn(board, snake, null);
            Point pos = food.getPosition();
            assertTrue(board.isValidPosition(pos), "Food should always spawn in valid position");
            assertFalse(snake.contains(pos), "Food should never spawn on snake");
        }
    }

    @Test
    void testFoodDoesNotSpawnOnOtherFoods() {
        java.util.List<Food> otherFoods = new java.util.ArrayList<>();
        Food food1 = new Food();
        food1.spawn(board, snake, null);
        otherFoods.add(food1);
        
        food.spawn(board, snake, otherFoods);
        Point pos = food.getPosition();
        assertFalse(food1.getPosition().equals(pos), "Food should not spawn on other food");
    }

    @Test
    void testFoodInitialPosition() {
        Point initialPos = food.getPosition();
        assertNotNull(initialPos, "Food should have initial position");
        assertEquals(0, initialPos.x, "Initial food X should be 0");
        assertEquals(0, initialPos.y, "Initial food Y should be 0");
    }
}

