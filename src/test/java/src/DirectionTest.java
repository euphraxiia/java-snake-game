package src;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

// Tests for Direction enum logic
class DirectionTest {

    @Test
    void testUpIsOppositeOfDown() {
        assertTrue(Direction.UP.isOpposite(Direction.DOWN), "UP should be opposite of DOWN");
        assertTrue(Direction.DOWN.isOpposite(Direction.UP), "DOWN should be opposite of UP");
    }

    @Test
    void testLeftIsOppositeOfRight() {
        assertTrue(Direction.LEFT.isOpposite(Direction.RIGHT), "LEFT should be opposite of RIGHT");
        assertTrue(Direction.RIGHT.isOpposite(Direction.LEFT), "RIGHT should be opposite of LEFT");
    }

    @Test
    void testUpIsNotOppositeOfLeft() {
        assertFalse(Direction.UP.isOpposite(Direction.LEFT), "UP should not be opposite of LEFT");
    }

    @Test
    void testUpIsNotOppositeOfRight() {
        assertFalse(Direction.UP.isOpposite(Direction.RIGHT), "UP should not be opposite of RIGHT");
    }

    @Test
    void testDownIsNotOppositeOfLeft() {
        assertFalse(Direction.DOWN.isOpposite(Direction.LEFT), "DOWN should not be opposite of LEFT");
    }

    @Test
    void testDownIsNotOppositeOfRight() {
        assertFalse(Direction.DOWN.isOpposite(Direction.RIGHT), "DOWN should not be opposite of RIGHT");
    }

    @Test
    void testDirectionIsNotOppositeOfNull() {
        assertFalse(Direction.UP.isOpposite(null), "Direction should not be opposite of null");
    }

    @Test
    void testDirectionIsNotOppositeOfItself() {
        assertFalse(Direction.UP.isOpposite(Direction.UP), "Direction should not be opposite of itself");
        assertFalse(Direction.DOWN.isOpposite(Direction.DOWN), "Direction should not be opposite of itself");
        assertFalse(Direction.LEFT.isOpposite(Direction.LEFT), "Direction should not be opposite of itself");
        assertFalse(Direction.RIGHT.isOpposite(Direction.RIGHT), "Direction should not be opposite of itself");
    }
}

