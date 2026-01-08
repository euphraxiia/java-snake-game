package src;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

// Manages game state, collisions, score, and game loop logic
public class GameEngine {
    public enum GameState {
        NAME_INPUT, MENU, PLAYING, PAUSED, GAME_OVER
    }

    private final Board board;
    private Snake snake;
    private List<Food> regularFoods;
    private BonusFood bonusFood;
    private GameState state;
    private int score;
    private String playerName;
    private Direction pendingDirection;
    private int tickInterval;
    private long lastBonusSpawnTime;
    private static final long BONUS_SPAWN_INTERVAL = 15000;
    private static final int MAX_REGULAR_FOODS = 4;

    public GameEngine(int boardWidth, int boardHeight) {
        this.board = new Board(boardWidth, boardHeight);
        this.state = GameState.NAME_INPUT;
        this.score = 0;
        this.playerName = "";
        this.tickInterval = 150;
        this.pendingDirection = null;
        initializeGame();
    }

    private void initializeGame() {
        Point startPos = new Point(board.getWidth() / 2, board.getHeight() / 2);
        this.snake = new Snake(startPos, Direction.RIGHT);
        this.regularFoods = new ArrayList<>();
        for (int i = 0; i < MAX_REGULAR_FOODS; i++) {
            spawnRegularFood();
        }
        this.bonusFood = new BonusFood();
        this.lastBonusSpawnTime = System.currentTimeMillis();
    }

    private void spawnRegularFood() {
        Food food = new Food();
        food.spawn(board, snake, regularFoods);
        if (food.getPosition() != null && board.isValidPosition(food.getPosition()) && !snake.contains(food.getPosition())) {
            regularFoods.add(food);
        }
    }

    public void startGame() {
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "Player";
        }
        initializeGame();
        this.state = GameState.PLAYING;
        this.score = 0;
        this.pendingDirection = null;
    }

    public void setNameAndStart() {
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "Player";
        }
        startGame();
    }

    public void update() {
        if (state != GameState.PLAYING) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        bonusFood.update(currentTime);

        if (pendingDirection != null) {
            snake.changeDirection(pendingDirection);
            pendingDirection = null;
        }

        Point newHead = snake.move();

        if (board.isWallCollision(newHead)) {
            state = GameState.GAME_OVER;
            return;
        }

        if (snake.checkSelfCollision()) {
            state = GameState.GAME_OVER;
            return;
        }

        for (int i = regularFoods.size() - 1; i >= 0; i--) {
            Food food = regularFoods.get(i);
            if (food == null) continue;
            Point foodPos = food.getPosition();
            if (foodPos == null) continue;
            int dx = Math.abs(newHead.x - foodPos.x);
            int dy = Math.abs(newHead.y - foodPos.y);
            if (dx <= 1 && dy <= 1) {
                snake.markForGrowth();
                score++;
                regularFoods.remove(i);
                spawnRegularFood();
                if (tickInterval > 80) {
                    tickInterval = Math.max(80, tickInterval - 2);
                }
                break;
            }
        }

        if (bonusFood.isActive()) {
            Point bonusPos = bonusFood.getPosition();
            if (bonusPos != null) {
                int dx = Math.abs(newHead.x - bonusPos.x);
                int dy = Math.abs(newHead.y - bonusPos.y);
                int foodSize = bonusFood.getType().getSize() / 2;
                if (dx <= foodSize && dy <= foodSize) {
                    snake.markForGrowth();
                    score += bonusFood.getPointValue();
                    bonusFood.deactivate();
                }
            }
        }

        if (!bonusFood.isActive() && (currentTime - lastBonusSpawnTime) > BONUS_SPAWN_INTERVAL) {
            bonusFood.spawn(board, snake, currentTime);
            if (bonusFood.isActive() && bonusFood.getPosition() != null) {
                Point bonusPos = bonusFood.getPosition();
                for (Food food : regularFoods) {
                    if (food.getPosition() != null && 
                        food.getPosition().x == bonusPos.x && 
                        food.getPosition().y == bonusPos.y) {
                        bonusFood.deactivate();
                        break;
                    }
                }
            }
            lastBonusSpawnTime = currentTime;
        }
    }

    public void requestDirectionChange(Direction direction) {
        if (state == GameState.PLAYING) {
            pendingDirection = direction;
        }
    }

    public void calculateDirectionFromMouse(Point mousePos, int panelWidth, int panelHeight) {
        if (state != GameState.PLAYING) {
            return;
        }

        Point head = snake.getHead();
        int logicalWidth = board.getWidth();
        int logicalHeight = board.getHeight();

        int headScreenX = (head.x * panelWidth) / logicalWidth;
        int headScreenY = (head.y * panelHeight) / logicalHeight;

        int deltaX = mousePos.x - headScreenX;
        int deltaY = mousePos.y - headScreenY;

        Direction newDirection;
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            newDirection = deltaX > 0 ? Direction.RIGHT : Direction.LEFT;
        } else {
            newDirection = deltaY > 0 ? Direction.DOWN : Direction.UP;
        }

        requestDirectionChange(newDirection);
    }

    public Board getBoard() {
        return board;
    }

    public Snake getSnake() {
        return snake;
    }

    public List<Food> getRegularFoods() {
        return regularFoods;
    }

    public BonusFood getBonusFood() {
        return bonusFood;
    }

    public GameState getState() {
        return state;
    }

    public void togglePause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        } else if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
        }
    }

    public int getScore() {
        return score;
    }

    public int getTickInterval() {
        return tickInterval;
    }

    public void setPlayerName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.playerName = name.trim();
        }
    }

    public void appendToPlayerName(char c) {
        if (playerName == null) {
            playerName = "";
        }
        if (c == '\b' && playerName.length() > 0) {
            playerName = playerName.substring(0, playerName.length() - 1);
        } else if (c >= 32 && c < 127 && playerName.length() < 20) {
            playerName += c;
        }
    }

    public String getPlayerName() {
        return playerName;
    }
}

