package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Point;
import static org.junit.jupiter.api.Assertions.*;

// Tests for Snake movement, growth, and body management
class SnakeTest {

    private Snake snake;

    @BeforeEach
    void setUp() {
        Point startPos = new Point(10, 10);
        snake = new Snake(startPos, Direction.RIGHT);
    }

    @Test
    void testSnakeInitialisation() {
        Point head = snake.getHead();
        assertEquals(10, head.x, "Snake should start at x=10");
        assertEquals(10, head.y, "Snake should start at y=10");
        assertEquals(1, snake.getBody().size(), "Snake should have length 1 initially");
        assertEquals(Direction.RIGHT, snake.getCurrentDirection(), "Snake should start facing RIGHT");
    }

    @Test
    void testSnakeMoveRight() {
        Point oldHead = snake.getHead();
        Point newHead = snake.move();
        assertEquals(oldHead.x + 1, newHead.x, "Snake should move right (x increases)");
        assertEquals(oldHead.y, newHead.y, "Snake Y should not change when moving right");
        assertEquals(newHead, snake.getHead(), "New head should be at front of body");
    }

    @Test
    void testSnakeMoveLeft() {
        snake.changeDirection(Direction.UP);
        snake.move();
        snake.changeDirection(Direction.LEFT);
        Point oldHead = snake.getHead();
        Point newHead = snake.move();
        assertEquals(oldHead.x - 1, newHead.x, "Snake should move left (x decreases)");
        assertEquals(oldHead.y, newHead.y, "Snake Y should not change when moving left");
    }

    @Test
    void testSnakeMoveUp() {
        snake.changeDirection(Direction.UP);
        Point oldHead = snake.getHead();
        Point newHead = snake.move();
        assertEquals(oldHead.x, newHead.x, "Snake X should not change when moving up");
        assertEquals(oldHead.y - 1, newHead.y, "Snake should move up (y decreases)");
    }

    @Test
    void testSnakeMoveDown() {
        snake.changeDirection(Direction.DOWN);
        Point oldHead = snake.getHead();
        Point newHead = snake.move();
        assertEquals(oldHead.x, newHead.x, "Snake X should not change when moving down");
        assertEquals(oldHead.y + 1, newHead.y, "Snake should move down (y increases)");
    }

    @Test
    void testSnakeTailRemovedWhenNotGrowing() {
        Point initialHead = snake.getHead();
        snake.move();
        assertEquals(1, snake.getBody().size(), "Snake length should remain 1 when not growing");
        assertNotEquals(initialHead, snake.getHead(), "Head should have moved");
    }

    @Test
    void testSnakeGrowsWhenMarkedForGrowth() {
        snake.markForGrowth();
        Point oldHead = snake.getHead();
        snake.move();
        assertEquals(2, snake.getBody().size(), "Snake should grow to length 2");
        assertTrue(snake.getBody().contains(oldHead), "Old head should still be in body after growth");
    }

    @Test
    void testSnakeGrowsMultipleTimes() {
        for (int i = 0; i < 5; i++) {
            snake.markForGrowth();
            snake.move();
        }
        assertEquals(6, snake.getBody().size(), "Snake should grow to length 6 after 5 growths");
    }

    @Test
    void testSnakeHeadIsAlwaysAtFront() {
        snake.markForGrowth();
        snake.move();
        var body = snake.getBody();
        Point head = snake.getHead();
        assertEquals(head, body.getFirst(), "Head should always be at front of deque");
    }

    @Test
    void testSnakeBodyPositionsUpdateCorrectly() {
        Point pos1 = snake.getHead();
        snake.markForGrowth();
        snake.move();
        Point pos2 = snake.getHead();
        snake.markForGrowth();
        snake.move();
        Point pos3 = snake.getHead();

        var body = snake.getBody();
        assertTrue(body.contains(pos1), "Body should contain first position");
        assertTrue(body.contains(pos2), "Body should contain second position");
        assertTrue(body.contains(pos3), "Body should contain third position");
        assertEquals(3, body.size(), "Body should have 3 segments");
    }

    @Test
    void testSnakePreventsIllegal180DegreeTurn() {
        snake.changeDirection(Direction.LEFT);
        assertEquals(Direction.RIGHT, snake.getCurrentDirection(), "Should not allow 180-degree turn RIGHT->LEFT");
    }

    @Test
    void testSnakeAllowsValidDirectionChange() {
        snake.changeDirection(Direction.UP);
        assertEquals(Direction.UP, snake.getCurrentDirection(), "Should allow valid direction change RIGHT->UP");
    }

    @Test
    void testSnakeSelfCollisionWithBody() {
        snake.markForGrowth();
        snake.move();
        snake.changeDirection(Direction.UP);
        snake.markForGrowth();
        snake.move();
        snake.changeDirection(Direction.LEFT);
        snake.markForGrowth();
        snake.move();
        snake.changeDirection(Direction.DOWN);
        snake.move();
        assertTrue(snake.checkSelfCollision(), "Snake should detect self-collision when head hits body");
    }

    @Test
    void testSnakeNoSelfCollisionWhenValid() {
        snake.markForGrowth();
        snake.move();
        assertFalse(snake.checkSelfCollision(), "Snake should not have self-collision when valid");
    }

    @Test
    void testSnakeContainsMethod() {
        Point head = snake.getHead();
        assertTrue(snake.contains(head), "Snake should contain its head position");
    }

    @Test
    void testSnakeDoesNotContainOtherPosition() {
        Point otherPos = new Point(5, 5);
        assertFalse(snake.contains(otherPos), "Snake should not contain unrelated position");
    }

    @Test
    void testSnakeDirectionChangeWithNull() {
        Direction original = snake.getCurrentDirection();
        snake.changeDirection(null);
        assertEquals(original, snake.getCurrentDirection(), "Direction should not change with null");
    }
}

