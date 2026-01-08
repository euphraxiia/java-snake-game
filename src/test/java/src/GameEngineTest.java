package src;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.awt.Point;
import static org.junit.jupiter.api.Assertions.*;

// Tests for GameEngine game logic, collisions, scoring, and state management
class GameEngineTest {

    private GameEngine engine;
    private static final int BOARD_WIDTH = 20;
    private static final int BOARD_HEIGHT = 15;

    @BeforeEach
    void setUp() {
        engine = new GameEngine(BOARD_WIDTH, BOARD_HEIGHT);
    }

    @Test
    void testInitialGameState() {
        assertEquals(GameEngine.GameState.NAME_INPUT, engine.getState(), "Initial state should be NAME_INPUT");
        assertEquals(0, engine.getScore(), "Initial score should be 0");
    }

    @Test
    void testStartGameInitialisesCorrectly() {
        engine.startGame();
        assertEquals(GameEngine.GameState.PLAYING, engine.getState(), "State should be PLAYING after start");
        assertEquals(0, engine.getScore(), "Score should be 0 at game start");
        assertNotNull(engine.getSnake(), "Snake should be initialised");
        assertNotNull(engine.getRegularFoods(), "Regular foods should be initialised");
        assertFalse(engine.getRegularFoods().isEmpty(), "Should have regular foods");
    }

    @Test
    void testSnakeCollidesWithTopWall() {
        engine.startGame();
        Snake snake = engine.getSnake();
        while (snake.getHead().y > 0) {
            snake.changeDirection(Direction.UP);
            engine.update();
        }
        snake.changeDirection(Direction.UP);
        engine.update();
        assertEquals(GameEngine.GameState.GAME_OVER, engine.getState(), "Game should end on top wall collision");
    }

    @Test
    void testSnakeCollidesWithBottomWall() {
        engine.startGame();
        Snake snake = engine.getSnake();
        while (snake.getHead().y < BOARD_HEIGHT - 1) {
            snake.changeDirection(Direction.DOWN);
            engine.update();
        }
        snake.changeDirection(Direction.DOWN);
        engine.update();
        assertEquals(GameEngine.GameState.GAME_OVER, engine.getState(), "Game should end on bottom wall collision");
    }

    @Test
    void testSnakeCollidesWithLeftWall() {
        engine.startGame();
        Snake snake = engine.getSnake();
        while (snake.getHead().x > 0) {
            snake.changeDirection(Direction.LEFT);
            engine.update();
        }
        snake.changeDirection(Direction.LEFT);
        engine.update();
        assertEquals(GameEngine.GameState.GAME_OVER, engine.getState(), "Game should end on left wall collision");
    }

    @Test
    void testSnakeCollidesWithRightWall() {
        engine.startGame();
        Snake snake = engine.getSnake();
        while (snake.getHead().x < BOARD_WIDTH - 1) {
            snake.changeDirection(Direction.RIGHT);
            engine.update();
        }
        snake.changeDirection(Direction.RIGHT);
        engine.update();
        assertEquals(GameEngine.GameState.GAME_OVER, engine.getState(), "Game should end on right wall collision");
    }

    @Test
    void testSnakeSelfCollisionTriggersGameOver() {
        engine.startGame();
        Snake snake = engine.getSnake();
        snake.markForGrowth();
        engine.update();
        snake.changeDirection(Direction.UP);
        snake.markForGrowth();
        engine.update();
        snake.changeDirection(Direction.LEFT);
        snake.markForGrowth();
        engine.update();
        snake.changeDirection(Direction.DOWN);
        engine.update();
        assertEquals(GameEngine.GameState.GAME_OVER, engine.getState(), "Game should end on self-collision");
    }

    @Test
    void testNoFalsePositiveCollision() {
        engine.startGame();
        Snake snake = engine.getSnake();
        for (int i = 0; i < 5; i++) {
            engine.update();
        }
        assertEquals(GameEngine.GameState.PLAYING, engine.getState(), "Game should continue when no collision");
    }

    @Test
    void testScoreIncreasesWhenEatingFood() {
        engine.startGame();
        Snake snake = engine.getSnake();
        var foods = engine.getRegularFoods();
        Food food = foods.get(0);
        Point foodPos = food.getPosition();
        int initialScore = engine.getScore();

        while (!snake.getHead().equals(foodPos)) {
            Point head = snake.getHead();
            if (head.x < foodPos.x) {
                snake.changeDirection(Direction.RIGHT);
            } else if (head.x > foodPos.x) {
                snake.changeDirection(Direction.LEFT);
            } else if (head.y < foodPos.y) {
                snake.changeDirection(Direction.DOWN);
            } else {
                snake.changeDirection(Direction.UP);
            }
            engine.update();
        }

        assertEquals(initialScore + 1, engine.getScore(), "Score should increase by 1 when eating food");
    }

    @Test
    void testSnakeGrowsWhenEatingFood() {
        engine.startGame();
        Snake snake = engine.getSnake();
        var foods = engine.getRegularFoods();
        Food food = foods.get(0);
        int initialLength = snake.getBody().size();

        Point foodPos = food.getPosition();
        while (!snake.getHead().equals(foodPos)) {
            Point head = snake.getHead();
            if (head.x < foodPos.x) {
                snake.changeDirection(Direction.RIGHT);
            } else if (head.x > foodPos.x) {
                snake.changeDirection(Direction.LEFT);
            } else if (head.y < foodPos.y) {
                snake.changeDirection(Direction.DOWN);
            } else {
                snake.changeDirection(Direction.UP);
            }
            engine.update();
        }

        assertEquals(initialLength + 1, snake.getBody().size(), "Snake should grow by 1 segment when eating food");
    }

    @Test
    void testNewFoodSpawnsAfterConsumption() {
        engine.startGame();
        Snake snake = engine.getSnake();
        var foods = engine.getRegularFoods();
        Food food = foods.get(0);
        Point oldFoodPos = food.getPosition();

        Point foodPos = oldFoodPos;
        while (!snake.getHead().equals(foodPos)) {
            Point head = snake.getHead();
            if (head.x < foodPos.x) {
                snake.changeDirection(Direction.RIGHT);
            } else if (head.x > foodPos.x) {
                snake.changeDirection(Direction.LEFT);
            } else if (head.y < foodPos.y) {
                snake.changeDirection(Direction.DOWN);
            } else {
                snake.changeDirection(Direction.UP);
            }
            engine.update();
        }

        var newFoods = engine.getRegularFoods();
        assertFalse(newFoods.isEmpty(), "Should have foods after eating");
        boolean foundNewFood = newFoods.stream().anyMatch(f -> !f.getPosition().equals(oldFoodPos));
        assertTrue(foundNewFood, "New food should spawn at different position");
    }

    @Test
    void testValidDirectionChangeIsAccepted() {
        engine.startGame();
        engine.requestDirectionChange(Direction.UP);
        engine.update();
        assertEquals(Direction.UP, engine.getSnake().getCurrentDirection(), "Valid direction change should be accepted");
    }

    @Test
    void testIllegal180DegreeTurnIsPrevented() {
        engine.startGame();
        Snake snake = engine.getSnake();
        snake.changeDirection(Direction.UP);
        engine.requestDirectionChange(Direction.DOWN);
        engine.update();
        assertNotEquals(Direction.DOWN, snake.getCurrentDirection(), "180-degree turn should be prevented");
    }

    @Test
    void testDirectionOnlyChangesOncePerTick() {
        engine.startGame();
        engine.requestDirectionChange(Direction.UP);
        engine.requestDirectionChange(Direction.DOWN);
        engine.update();
        assertEquals(Direction.UP, engine.getSnake().getCurrentDirection(), "Only first direction change should apply");
    }

    @Test
    void testGameOverStateIsSetCorrectly() {
        engine.startGame();
        Snake snake = engine.getSnake();
        while (snake.getHead().x < BOARD_WIDTH - 1) {
            snake.changeDirection(Direction.RIGHT);
            engine.update();
        }
        snake.changeDirection(Direction.RIGHT);
        engine.update();
        assertEquals(GameEngine.GameState.GAME_OVER, engine.getState(), "Game over state should be set after collision");
    }

    @Test
    void testScoreCalculationIsAccurate() {
        engine.startGame();
        Snake snake = engine.getSnake();
        for (int i = 0; i < 3; i++) {
            var foods = engine.getRegularFoods();
            if (foods.isEmpty()) break;
            Food food = foods.get(0);
            Point foodPos = food.getPosition();
            while (!snake.getHead().equals(foodPos)) {
                Point head = snake.getHead();
                if (head.x < foodPos.x) {
                    snake.changeDirection(Direction.RIGHT);
                } else if (head.x > foodPos.x) {
                    snake.changeDirection(Direction.LEFT);
                } else if (head.y < foodPos.y) {
                    snake.changeDirection(Direction.DOWN);
                } else {
                    snake.changeDirection(Direction.UP);
                }
                engine.update();
            }
        }
        assertEquals(3, engine.getScore(), "Score should accurately reflect number of foods eaten");
    }

    @Test
    void testUpdateDoesNothingInNameInputState() {
        Point initialHead = engine.getSnake().getHead();
        engine.update();
        assertEquals(initialHead, engine.getSnake().getHead(), "Update should not change snake in NAME_INPUT state");
    }

    @Test
    void testUpdateDoesNothingInGameOverState() {
        engine.startGame();
        Snake snake = engine.getSnake();
        while (snake.getHead().x < BOARD_WIDTH - 1) {
            snake.changeDirection(Direction.RIGHT);
            engine.update();
        }
        snake.changeDirection(Direction.RIGHT);
        engine.update();
        Point headAfterGameOver = snake.getHead();
        engine.update();
        assertEquals(headAfterGameOver, snake.getHead(), "Update should not change snake in GAME_OVER state");
    }

    @Test
    void testDirectionChangeNotAcceptedInNameInputState() {
        engine.requestDirectionChange(Direction.UP);
        engine.update();
        assertNotEquals(Direction.UP, engine.getSnake().getCurrentDirection(), "Direction change should not work in NAME_INPUT state");
    }

    @Test
    void testDirectionChangeNotAcceptedInGameOverState() {
        engine.startGame();
        Snake snake = engine.getSnake();
        while (snake.getHead().x < BOARD_WIDTH - 1) {
            snake.changeDirection(Direction.RIGHT);
            engine.update();
        }
        snake.changeDirection(Direction.RIGHT);
        engine.update();
        Direction beforeChange = snake.getCurrentDirection();
        engine.requestDirectionChange(Direction.UP);
        engine.update();
        assertEquals(beforeChange, snake.getCurrentDirection(), "Direction change should not work in GAME_OVER state");
    }

    @Test
    void testTickIntervalDecreasesWithScore() {
        engine.startGame();
        int initialInterval = engine.getTickInterval();
        Snake snake = engine.getSnake();
        var foods = engine.getRegularFoods();
        Food food = foods.get(0);
        Point foodPos = food.getPosition();
        while (!snake.getHead().equals(foodPos)) {
            Point head = snake.getHead();
            if (head.x < foodPos.x) {
                snake.changeDirection(Direction.RIGHT);
            } else if (head.x > foodPos.x) {
                snake.changeDirection(Direction.LEFT);
            } else if (head.y < foodPos.y) {
                snake.changeDirection(Direction.DOWN);
            } else {
                snake.changeDirection(Direction.UP);
            }
            engine.update();
        }
        assertTrue(engine.getTickInterval() <= initialInterval, "Tick interval should decrease or stay same after eating food");
    }

    @Test
    void testTickIntervalHasMinimum() {
        engine.startGame();
        Snake snake = engine.getSnake();
        for (int i = 0; i < 50; i++) {
            var foods = engine.getRegularFoods();
            if (foods.isEmpty() || engine.getState() != GameEngine.GameState.PLAYING) break;
            Food food = foods.get(0);
            Point foodPos = food.getPosition();
            while (!snake.getHead().equals(foodPos) && engine.getState() == GameEngine.GameState.PLAYING) {
                Point head = snake.getHead();
                if (head.x < foodPos.x) {
                    snake.changeDirection(Direction.RIGHT);
                } else if (head.x > foodPos.x) {
                    snake.changeDirection(Direction.LEFT);
                } else if (head.y < foodPos.y) {
                    snake.changeDirection(Direction.DOWN);
                } else {
                    snake.changeDirection(Direction.UP);
                }
                engine.update();
            }
        }
        assertTrue(engine.getTickInterval() >= 80, "Tick interval should not go below minimum of 80ms");
    }

    @Test
    void testImmediateCollisionGameOver() {
        engine.startGame();
        Snake snake = engine.getSnake();
        Point head = snake.getHead();
        if (head.x == BOARD_WIDTH - 1) {
            snake.changeDirection(Direction.LEFT);
        } else {
            while (snake.getHead().x < BOARD_WIDTH - 1) {
                snake.changeDirection(Direction.RIGHT);
                engine.update();
            }
        }
        snake.changeDirection(Direction.RIGHT);
        engine.update();
        assertEquals(GameEngine.GameState.GAME_OVER, engine.getState(), "Game should end immediately on wall collision");
    }

    @Test
    void testCalculateDirectionFromMouseInPlayingState() {
        engine.startGame();
        Point mousePos = new Point(100, 50);
        engine.calculateDirectionFromMouse(mousePos, 640, 480);
        engine.update();
        assertNotNull(engine.getSnake().getCurrentDirection(), "Mouse direction should be calculated in PLAYING state");
    }

    @Test
    void testCalculateDirectionFromMouseNotInNameInputState() {
        int initialOrdinal = engine.getSnake().getCurrentDirection().ordinal();
        Point mousePos = new Point(100, 50);
        engine.calculateDirectionFromMouse(mousePos, 640, 480);
        engine.update();
        assertEquals(initialOrdinal, engine.getSnake().getCurrentDirection().ordinal(), "Mouse direction should not work in NAME_INPUT state");
    }

    @Test
    void testMultipleRegularFoodsSpawn() {
        engine.startGame();
        var foods = engine.getRegularFoods();
        assertTrue(foods.size() >= 3 && foods.size() <= 5, "Should have 3-5 regular foods");
    }

    @Test
    void testFoodCountMaintainsAfterEating() {
        engine.startGame();
        Snake snake = engine.getSnake();
        var foods = engine.getRegularFoods();
        int initialCount = foods.size();
        Food food = foods.get(0);
        Point foodPos = food.getPosition();
        
        while (!snake.getHead().equals(foodPos)) {
            Point head = snake.getHead();
            if (head.x < foodPos.x) {
                snake.changeDirection(Direction.RIGHT);
            } else if (head.x > foodPos.x) {
                snake.changeDirection(Direction.LEFT);
            } else if (head.y < foodPos.y) {
                snake.changeDirection(Direction.DOWN);
            } else {
                snake.changeDirection(Direction.UP);
            }
            engine.update();
        }
        
        var newFoods = engine.getRegularFoods();
        assertEquals(initialCount, newFoods.size(), "Food count should remain constant");
    }

    @Test
    void testPauseToggle() {
        engine.startGame();
        assertEquals(GameEngine.GameState.PLAYING, engine.getState());
        engine.togglePause();
        assertEquals(GameEngine.GameState.PAUSED, engine.getState());
        engine.togglePause();
        assertEquals(GameEngine.GameState.PLAYING, engine.getState());
    }

    @Test
    void testUpdateDoesNothingWhenPaused() {
        engine.startGame();
        Point initialHead = engine.getSnake().getHead();
        engine.togglePause();
        engine.update();
        assertEquals(initialHead, engine.getSnake().getHead(), "Update should not change snake when paused");
    }

    @Test
    void testBonusFoodExists() {
        engine.startGame();
        assertNotNull(engine.getBonusFood(), "Bonus food should exist");
    }
}

