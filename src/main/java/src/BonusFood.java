package src;

import java.awt.Color;
import java.awt.Point;
import java.util.Random;

// Bonus food types with different values and properties
enum BonusFoodType {
    GOLDEN_APPLE(3, 10, new Color(255, 215, 0), 4),
    DIAMOND_BERRY(5, 8, new Color(0, 255, 255), 5),
    RUBY_FRUIT(10, 5, new Color(255, 0, 255), 6),
    RAINBOW_STAR(15, 4, Color.WHITE, 7);

    private final int points;
    private final int duration;
    private final Color color;
    private final int size;

    BonusFoodType(int points, int duration, Color color, int size) {
        this.points = points;
        this.duration = duration;
        this.color = color;
        this.size = size;
    }

    public int getPoints() { return points; }
    public int getDuration() { return duration; }
    public Color getColor() { return color; }
    public int getSize() { return size; }

    public static BonusFoodType selectRandomType() {
        Random random = new Random();
        double roll = random.nextDouble();
        if (roll < 0.50) return GOLDEN_APPLE;
        if (roll < 0.80) return DIAMOND_BERRY;
        if (roll < 0.95) return RUBY_FRUIT;
        return RAINBOW_STAR;
    }
}

// Represents bonus food with timer and higher point value
public class BonusFood {
    private Point position;
    private Random random;
    private int timeRemaining;
    private BonusFoodType type;
    private long spawnTime;
    private boolean active;
    private int animationFrame;
    private int rainbowFrame;

    public BonusFood() {
        this.random = new Random();
        this.position = new Point(0, 0);
        this.active = false;
        this.animationFrame = 0;
        this.rainbowFrame = 0;
    }

    public Point getPosition() {
        return position;
    }

    public boolean isActive() {
        return active;
    }

    public int getTimeRemaining() {
        return timeRemaining;
    }

    public int getPointValue() {
        return type != null ? type.getPoints() : 0;
    }

    public BonusFoodType getType() {
        return type;
    }

    public void update(long currentTime) {
        if (!active) return;
        animationFrame++;
        rainbowFrame++;
        timeRemaining = (int) Math.max(0, (spawnTime + type.getDuration() * 1000L - currentTime) / 1000);
        if (timeRemaining <= 0) {
            active = false;
        }
    }

    public void spawn(Board board, Snake snake, long currentTime) {
        this.type = BonusFoodType.selectRandomType();
        int attempts = 0;
        Point newPos = null;
        boolean valid;
        do {
            int x = random.nextInt(board.getWidth());
            int y = random.nextInt(board.getHeight());
            newPos = new Point(x, y);
            valid = board.isValidPosition(newPos) && !snake.contains(newPos);
            attempts++;
        } while (!valid && attempts < 1000);
        
        if (valid && newPos != null && board.isValidPosition(newPos)) {
            this.position = newPos;
            this.spawnTime = currentTime;
            this.timeRemaining = type.getDuration();
            this.active = true;
            this.animationFrame = 0;
            this.rainbowFrame = 0;
        } else {
            this.active = false;
        }
    }

    public void deactivate() {
        this.active = false;
    }

    public int getAnimationFrame() {
        return animationFrame;
    }

    public int getRainbowFrame() {
        return rainbowFrame;
    }
}
