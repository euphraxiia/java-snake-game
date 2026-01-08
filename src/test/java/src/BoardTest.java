package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Point;
import static org.junit.jupiter.api.Assertions.*;

// Tests for Board boundary checking and position validation
class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(20, 15);
    }

    @Test
    void testBoardInitialisation() {
        assertEquals(20, board.getWidth(), "Board width should be 20");
        assertEquals(15, board.getHeight(), "Board height should be 15");
    }

    @Test
    void testValidPositionAtOrigin() {
        Point pos = new Point(0, 0);
        assertTrue(board.isValidPosition(pos), "Origin (0,0) should be valid");
        assertFalse(board.isWallCollision(pos), "Origin should not be wall collision");
    }

    @Test
    void testValidPositionAtCenter() {
        Point pos = new Point(10, 7);
        assertTrue(board.isValidPosition(pos), "Center position should be valid");
        assertFalse(board.isWallCollision(pos), "Center position should not be wall collision");
    }

    @Test
    void testValidPositionAtMaxBounds() {
        Point pos = new Point(19, 14);
        assertTrue(board.isValidPosition(pos), "Max bounds position should be valid");
        assertFalse(board.isWallCollision(pos), "Max bounds should not be wall collision");
    }

    @Test
    void testInvalidPositionNegativeX() {
        Point pos = new Point(-1, 5);
        assertFalse(board.isValidPosition(pos), "Negative X should be invalid");
        assertTrue(board.isWallCollision(pos), "Negative X should be wall collision");
    }

    @Test
    void testInvalidPositionNegativeY() {
        Point pos = new Point(5, -1);
        assertFalse(board.isValidPosition(pos), "Negative Y should be invalid");
        assertTrue(board.isWallCollision(pos), "Negative Y should be wall collision");
    }

    @Test
    void testInvalidPositionXTooLarge() {
        Point pos = new Point(20, 5);
        assertFalse(board.isValidPosition(pos), "X equal to width should be invalid");
        assertTrue(board.isWallCollision(pos), "X equal to width should be wall collision");
    }

    @Test
    void testInvalidPositionYTooLarge() {
        Point pos = new Point(5, 15);
        assertFalse(board.isValidPosition(pos), "Y equal to height should be invalid");
        assertTrue(board.isWallCollision(pos), "Y equal to height should be wall collision");
    }

    @Test
    void testInvalidPositionBothOutOfBounds() {
        Point pos = new Point(25, 20);
        assertFalse(board.isValidPosition(pos), "Both coordinates out of bounds should be invalid");
        assertTrue(board.isWallCollision(pos), "Both coordinates out of bounds should be wall collision");
    }

    @Test
    void testWallCollisionTopWall() {
        Point pos = new Point(10, -1);
        assertTrue(board.isWallCollision(pos), "Top wall collision should be detected");
    }

    @Test
    void testWallCollisionBottomWall() {
        Point pos = new Point(10, 15);
        assertTrue(board.isWallCollision(pos), "Bottom wall collision should be detected");
    }

    @Test
    void testWallCollisionLeftWall() {
        Point pos = new Point(-1, 7);
        assertTrue(board.isWallCollision(pos), "Left wall collision should be detected");
    }

    @Test
    void testWallCollisionRightWall() {
        Point pos = new Point(20, 7);
        assertTrue(board.isWallCollision(pos), "Right wall collision should be detected");
    }
}

