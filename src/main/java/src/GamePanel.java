package src;

import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.*;

// Main game panel with professional rendering and enhanced features
public class GamePanel extends JPanel implements KeyListener, MouseMotionListener, MouseListener {
    private static final int BOARD_WIDTH = 100;
    private static final int BOARD_HEIGHT = 75;
    private static final int LOGICAL_WIDTH = 200;
    private static final int LOGICAL_HEIGHT = 150;
    private static final int PANEL_WIDTH = 1000;
    private static final int PANEL_HEIGHT = 700;
    private static final int PIXEL_SIZE = 2;

    private final GameEngine engine;
    private final HighScoreManager highScoreManager;
    private final BufferedImage pixelBuffer;
    private final Timer gameTimer;
    private final Timer animationTimer;
    private boolean paused;
    private boolean newHighScoreAchieved;
    private int tongueAnimationFrame;
    private Rectangle pauseButtonRect;
    private Rectangle playButtonRect;
    private boolean speedBoostActive;
    private int normalDelay;
    private int boostDelay;
    private java.util.Set<Integer> pressedKeys;

    private static final Color COLOR_BG = new Color(0x0A0A0A);
    private static final Color COLOR_TEXT_PRIMARY = new Color(0xFFFFFF);
    private static final Color COLOR_TEXT_SECONDARY = new Color(0xCCCCCC);
    private static final Color COLOR_TITLE = new Color(0x00FF00);
    private static final Color COLOR_ACCENT = new Color(0x00FFFF);
    private static final Color COLOR_SNAKE_HEAD = new Color(0x00FF00);
    private static final Color COLOR_SNAKE_BODY = new Color(0x00DC00);
    private static final Color COLOR_SNAKE_TAIL = new Color(0x00B400);
    private static final Color COLOR_FOOD = new Color(0xFF0000);
    private static final Color COLOR_TONGUE = new Color(0xFF0044);
    private static final Color COLOR_GRID = new Color(0x1A1A1A);

    public GamePanel(GameEngine engine, HighScoreManager highScoreManager) {
        this.engine = engine;
        this.highScoreManager = highScoreManager;
        this.pixelBuffer = new BufferedImage(LOGICAL_WIDTH, LOGICAL_HEIGHT, BufferedImage.TYPE_INT_RGB);
        this.paused = false;
        this.newHighScoreAchieved = false;
        this.tongueAnimationFrame = 0;
        this.pauseButtonRect = new Rectangle(PANEL_WIDTH - 80, 20, 50, 50);
        this.playButtonRect = new Rectangle(PANEL_WIDTH - 80, 20, 50, 50);
        this.speedBoostActive = false;
        this.normalDelay = engine.getTickInterval();
        this.boostDelay = normalDelay / 2;
        this.pressedKeys = new java.util.HashSet<>();

        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(COLOR_BG);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        addKeyListener(this);
        addMouseMotionListener(this);
        addMouseListener(this);

        gameTimer = new Timer(normalDelay, e -> {
            if (paused || engine.getState() != GameEngine.GameState.PLAYING) {
                return;
            }
            engine.update();
            updateTimerInterval();
            if (engine.getState() == GameEngine.GameState.GAME_OVER && !newHighScoreAchieved) {
                checkAndSaveHighScore();
            }
            repaint();
        });
        gameTimer.start();

        animationTimer = new Timer(100, e -> {
            tongueAnimationFrame++;
            repaint();
        });
        animationTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        GameEngine.GameState state = engine.getState();

        if (state == GameEngine.GameState.NAME_INPUT || state == GameEngine.GameState.MENU) {
            renderUIScreen(g2d, state);
        } else {
            renderGameplay(g2d, state);
        }
    }

    private void renderUIScreen(Graphics2D g, GameEngine.GameState state) {
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        int centerX = getWidth() / 2;
        int y = 100;

        g.setFont(new Font("Monospaced", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        String title = "SNAKE GAME";
        int titleWidth = fm.stringWidth(title);
        g.setColor(COLOR_TITLE);
        drawTextWithShadow(g, title, centerX - titleWidth / 2, y);

        y += 120;

        if (state == GameEngine.GameState.NAME_INPUT) {
            g.setFont(new Font("Monospaced", Font.PLAIN, 24));
            fm = g.getFontMetrics();
            String label = "Enter Your Name:";
            int labelWidth = fm.stringWidth(label);
            g.setColor(COLOR_TEXT_PRIMARY);
            g.drawString(label, centerX - labelWidth / 2, y);

            y += 50;

            String name = engine.getPlayerName();
            if (name == null) name = "";
            String displayName = name.isEmpty() ? "_" : name + "_";
            
            g.setFont(new Font("Monospaced", Font.BOLD, 28));
            fm = g.getFontMetrics();
            int inputWidth = Math.max(300, fm.stringWidth(displayName) + 40);
            int inputHeight = 50;
            int inputX = centerX - inputWidth / 2;
            int inputY = y - inputHeight + 10;

            g.setColor(new Color(0x1A1A1A));
            g.fillRoundRect(inputX, inputY, inputWidth, inputHeight, 8, 8);
            g.setColor(COLOR_ACCENT);
            g.setStroke(new BasicStroke(2));
            g.drawRoundRect(inputX, inputY, inputWidth, inputHeight, 8, 8);

            g.setColor(COLOR_ACCENT);
            g.drawString(displayName, inputX + 20, y);

            y += 80;

            g.setFont(new Font("Monospaced", Font.PLAIN, 20));
            fm = g.getFontMetrics();
            String instruction = "Press ENTER to Start Game";
            int instWidth = fm.stringWidth(instruction);
            g.setColor(new Color(0xFFFF00));
            g.drawString(instruction, centerX - instWidth / 2, y);
        } else {
            g.setFont(new Font("Monospaced", Font.BOLD, 32));
            fm = g.getFontMetrics();
            String startText = "PRESS SPACE TO START";
            int startWidth = fm.stringWidth(startText);
            g.setColor(COLOR_TEXT_PRIMARY);
            drawTextWithShadow(g, startText, centerX - startWidth / 2, y);
        }

        y += 100;

        g.setFont(new Font("Monospaced", Font.PLAIN, 18));
        fm = g.getFontMetrics();
        g.setColor(COLOR_TEXT_SECONDARY);
        
        String[] controls = {
            "Controls:",
            "• Arrow Keys to move",
            "• Mouse to guide snake",
            "• Hold arrow key for speed boost"
        };
        
        for (String control : controls) {
            int controlWidth = fm.stringWidth(control);
            g.drawString(control, centerX - controlWidth / 2, y);
            y += 30;
        }
    }

    private void renderGameplay(Graphics2D g2d, GameEngine.GameState state) {
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_SPEED);

        Graphics2D bufferG = pixelBuffer.createGraphics();
        bufferG.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        bufferG.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        bufferG.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        bufferG.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        renderGameToBuffer(bufferG, state);
        bufferG.dispose();

        int scaleX = PANEL_WIDTH / LOGICAL_WIDTH;
        int scaleY = PANEL_HEIGHT / LOGICAL_HEIGHT;
        int scale = Math.min(scaleX, scaleY);
        int gameWidth = LOGICAL_WIDTH * scale;
        int gameHeight = LOGICAL_HEIGHT * scale;
        int gameX = (PANEL_WIDTH - gameWidth) / 2;
        int gameY = (PANEL_HEIGHT - gameHeight) / 2;

        g2d.drawImage(pixelBuffer, gameX, gameY, gameWidth, gameHeight, null);

        renderGameUI(g2d, state);
        
        if (state == GameEngine.GameState.PAUSED || paused) {
            renderPauseOverlay(g2d);
        }
    }

    private void renderGameToBuffer(Graphics2D g, GameEngine.GameState state) {
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, LOGICAL_WIDTH, LOGICAL_HEIGHT);

        drawBackground(g);
        drawGameBorder(g);

        Snake snake = engine.getSnake();
        List<Food> foods = engine.getRegularFoods();
        BonusFood bonusFood = engine.getBonusFood();

        for (Food food : foods) {
            drawFood(g, food);
        }
        
        if (bonusFood.isActive()) {
            drawBonusFood(g, bonusFood);
        }
        
        drawSnake(g, snake);

        if (state == GameEngine.GameState.GAME_OVER) {
            renderGameOverToBuffer(g);
        }
    }

    private void drawBackground(Graphics2D g) {
        g.setColor(COLOR_GRID);
        int cellSize = 10;
        for (int x = 0; x < LOGICAL_WIDTH; x += cellSize) {
            g.drawLine(x, 0, x, LOGICAL_HEIGHT);
        }
        for (int y = 0; y < LOGICAL_HEIGHT; y += cellSize) {
            g.drawLine(0, y, LOGICAL_WIDTH, y);
        }

        drawCornerDecorations(g);
    }

    private void drawCornerDecorations(Graphics2D g) {
        g.setColor(new Color(199, 21, 133, 80));
        drawPixelFlower(g, 15, 15);
        g.setColor(new Color(75, 0, 130, 80));
        drawPixelFlower(g, LOGICAL_WIDTH - 25, 15);
        g.setColor(new Color(0, 139, 139, 80));
        drawPixelStar(g, 15, LOGICAL_HEIGHT - 25);
        g.setColor(new Color(199, 21, 133, 80));
        drawPixelStar(g, LOGICAL_WIDTH - 25, LOGICAL_HEIGHT - 25);
    }

    private void drawPixelFlower(Graphics2D g, int x, int y) {
        g.fillRect(x, y, 2, 2);
        g.fillRect(x + 2, y - 1, 2, 2);
        g.fillRect(x - 1, y + 2, 2, 2);
        g.fillRect(x + 2, y + 2, 2, 2);
        g.fillRect(x + 1, y + 1, 2, 2);
    }

    private void drawPixelStar(Graphics2D g, int x, int y) {
        g.fillRect(x + 2, y, 2, 2);
        g.fillRect(x, y + 2, 2, 2);
        g.fillRect(x + 4, y + 2, 2, 2);
        g.fillRect(x + 2, y + 4, 2, 2);
        g.fillRect(x + 2, y + 2, 2, 2);
    }

    private void drawGameBorder(Graphics2D g) {
        g.setColor(new Color(0x2A2A3A));
        g.setStroke(new BasicStroke(3));
        g.drawRect(2, 2, LOGICAL_WIDTH - 4, LOGICAL_HEIGHT - 4);
    }

    private void drawSnake(Graphics2D g, Snake snake) {
        var body = snake.getBody();
        if (body.isEmpty()) return;

        Direction dir = snake.getCurrentDirection();
        Point[] segments = body.toArray(new Point[0]);

        for (int i = segments.length - 1; i >= 0; i--) {
            Point seg = segments[i];
            int x = seg.x * PIXEL_SIZE;
            int y = seg.y * PIXEL_SIZE;

            if (i == 0) {
                drawSnakeHead(g, x, y, dir);
            } else if (i == segments.length - 1) {
                drawSnakeTail(g, x, y, segments[i - 1]);
            } else {
                drawSnakeBody(g, x, y);
            }
        }
    }

    private void drawSnakeHead(Graphics2D g, int x, int y, Direction dir) {
        g.setColor(COLOR_SNAKE_HEAD);
        g.fillRect(x, y, PIXEL_SIZE * 2, PIXEL_SIZE * 2);

        boolean showTongue = (tongueAnimationFrame / 3) % 2 == 0;
        
        switch (dir) {
            case UP -> {
                if (showTongue) {
                    g.setColor(COLOR_TONGUE);
                    g.fillRect(x + PIXEL_SIZE, y - PIXEL_SIZE, 1, PIXEL_SIZE);
                    g.fillRect(x + PIXEL_SIZE + 1, y - PIXEL_SIZE, 1, PIXEL_SIZE);
                }
                g.setColor(Color.BLACK);
                g.fillRect(x + 1, y + 1, 1, 1);
                g.fillRect(x + 2, y + 1, 1, 1);
            }
            case DOWN -> {
                if (showTongue) {
                    g.setColor(COLOR_TONGUE);
                    g.fillRect(x + PIXEL_SIZE, y + PIXEL_SIZE * 2, 1, PIXEL_SIZE);
                    g.fillRect(x + PIXEL_SIZE + 1, y + PIXEL_SIZE * 2, 1, PIXEL_SIZE);
                }
                g.setColor(Color.BLACK);
                g.fillRect(x + 1, y + 2, 1, 1);
                g.fillRect(x + 2, y + 2, 1, 1);
            }
            case LEFT -> {
                if (showTongue) {
                    g.setColor(COLOR_TONGUE);
                    g.fillRect(x - PIXEL_SIZE, y + PIXEL_SIZE, PIXEL_SIZE, 1);
                    g.fillRect(x - PIXEL_SIZE, y + PIXEL_SIZE + 1, PIXEL_SIZE, 1);
                }
                g.setColor(Color.BLACK);
                g.fillRect(x + 1, y + 1, 1, 1);
                g.fillRect(x + 1, y + 2, 1, 1);
            }
            case RIGHT -> {
                if (showTongue) {
                    g.setColor(COLOR_TONGUE);
                    g.fillRect(x + PIXEL_SIZE * 2, y + PIXEL_SIZE, PIXEL_SIZE, 1);
                    g.fillRect(x + PIXEL_SIZE * 2, y + PIXEL_SIZE + 1, PIXEL_SIZE, 1);
                }
                g.setColor(Color.BLACK);
                g.fillRect(x + 2, y + 1, 1, 1);
                g.fillRect(x + 2, y + 2, 1, 1);
            }
        }
    }

    private void drawSnakeBody(Graphics2D g, int x, int y) {
        g.setColor(COLOR_SNAKE_BODY);
        g.fillRect(x, y, PIXEL_SIZE, PIXEL_SIZE);
        g.fillRect(x + PIXEL_SIZE, y, PIXEL_SIZE, PIXEL_SIZE);
        g.fillRect(x, y + PIXEL_SIZE, PIXEL_SIZE, PIXEL_SIZE);
        g.fillRect(x + PIXEL_SIZE, y + PIXEL_SIZE, PIXEL_SIZE, PIXEL_SIZE);
    }

    private void drawSnakeTail(Graphics2D g, int x, int y, Point prevSeg) {
        g.setColor(COLOR_SNAKE_TAIL);
        int dx = prevSeg.x - (x / PIXEL_SIZE);
        int dy = prevSeg.y - (y / PIXEL_SIZE);
        
        if (Math.abs(dx) > Math.abs(dy)) {
            g.fillRect(x + (dx > 0 ? 0 : PIXEL_SIZE), y, PIXEL_SIZE, PIXEL_SIZE * 2);
        } else {
            g.fillRect(x, y + (dy > 0 ? 0 : PIXEL_SIZE), PIXEL_SIZE * 2, PIXEL_SIZE);
        }
    }

    private void drawFood(Graphics2D g, Food food) {
        Point pos = food.getPosition();
        if (pos == null) return;
        if (pos.x < 0 || pos.x >= BOARD_WIDTH || pos.y < 0 || pos.y >= BOARD_HEIGHT) return;
        int x = pos.x * PIXEL_SIZE;
        int y = pos.y * PIXEL_SIZE;
        if (x < 0 || x >= LOGICAL_WIDTH || y < 0 || y >= LOGICAL_HEIGHT) return;
        drawApple(g, x, y);
    }

    private void drawApple(Graphics2D g, int x, int y) {
        int centerX = x;
        int centerY = y;
        
        g.setColor(new Color(139, 69, 19));
        g.fillRect(centerX, centerY - 3, 2, 2);
        
        g.setColor(new Color(255, 0, 0));
        g.fillRect(centerX - 2, centerY - 1, 6, 6);
        g.fillRect(centerX - 1, centerY, 4, 4);
        g.fillRect(centerX - 2, centerY + 1, 2, 4);
        g.fillRect(centerX + 2, centerY + 1, 2, 4);
        g.fillRect(centerX - 1, centerY + 4, 4, 2);
        
        g.setColor(new Color(200, 0, 0));
        g.fillRect(centerX - 1, centerY + 1, 4, 3);
        
        g.setColor(Color.WHITE);
        g.fillRect(centerX, centerY, 2, 2);
        
        g.setColor(new Color(0, 200, 0));
        g.fillRect(centerX + 2, centerY - 2, 2, 1);
    }

    private void drawBonusFood(Graphics2D g, BonusFood bonusFood) {
        Point pos = bonusFood.getPosition();
        if (pos == null) return;
        if (pos.x < 0 || pos.x >= BOARD_WIDTH || pos.y < 0 || pos.y >= BOARD_HEIGHT) return;
        int x = pos.x * PIXEL_SIZE;
        int y = pos.y * PIXEL_SIZE;
        if (x < 0 || x >= LOGICAL_WIDTH || y < 0 || y >= LOGICAL_HEIGHT) return;
        
        BonusFoodType type = bonusFood.getType();
        switch (type) {
            case GOLDEN_APPLE -> drawGoldenBanana(g, x, y);
            case DIAMOND_BERRY -> drawCyanGrapes(g, x, y);
            case RUBY_FRUIT -> drawPurpleEggplant(g, x, y);
            case RAINBOW_STAR -> drawOrange(g, x, y, bonusFood.getRainbowFrame());
        }
        
        g.setFont(new Font("Monospaced", Font.BOLD, 8));
        g.setColor(Color.WHITE);
        String timer = bonusFood.getTimeRemaining() + "s";
        FontMetrics fm = g.getFontMetrics();
        int textX = x - fm.stringWidth(timer) / 2 + 6;
        g.drawString(timer, textX, y - 2);
    }

    private void drawGoldenBanana(Graphics2D g, int x, int y) {
        int centerX = x;
        int centerY = y;
        g.setColor(new Color(255, 215, 0));
        g.fillRect(centerX - 1, centerY - 2, 4, 2);
        g.fillRect(centerX - 2, centerY, 6, 2);
        g.fillRect(centerX - 2, centerY + 2, 6, 2);
        g.fillRect(centerX - 1, centerY + 4, 4, 2);
        g.fillRect(centerX, centerY + 5, 2, 1);
        g.setColor(new Color(200, 150, 0));
        g.fillRect(centerX - 1, centerY, 4, 3);
        g.setColor(new Color(139, 69, 19));
        g.fillRect(centerX - 2, centerY + 6, 2, 1);
        g.fillRect(centerX + 2, centerY + 5, 2, 1);
    }

    private void drawCyanGrapes(Graphics2D g, int x, int y) {
        int centerX = x;
        int centerY = y;
        g.setColor(new Color(0, 255, 255));
        g.fillRect(centerX - 1, centerY - 2, 2, 2);
        g.fillRect(centerX + 1, centerY - 2, 2, 2);
        g.fillRect(centerX - 2, centerY, 2, 2);
        g.fillRect(centerX, centerY, 2, 2);
        g.fillRect(centerX + 2, centerY, 2, 2);
        g.fillRect(centerX - 1, centerY + 2, 2, 2);
        g.fillRect(centerX + 1, centerY + 2, 2, 2);
        g.setColor(new Color(0, 200, 200));
        g.fillRect(centerX, centerY, 2, 2);
        g.setColor(new Color(139, 69, 19));
        g.fillRect(centerX, centerY - 3, 2, 1);
    }

    private void drawPurpleEggplant(Graphics2D g, int x, int y) {
        int centerX = x;
        int centerY = y;
        g.setColor(new Color(0, 200, 0));
        g.fillRect(centerX, centerY - 3, 2, 1);
        g.setColor(new Color(139, 0, 139));
        g.fillRect(centerX - 1, centerY - 2, 4, 2);
        g.fillRect(centerX - 2, centerY, 6, 2);
        g.fillRect(centerX - 2, centerY + 2, 6, 2);
        g.fillRect(centerX - 1, centerY + 4, 4, 2);
        g.fillRect(centerX, centerY + 5, 2, 1);
        g.setColor(new Color(100, 0, 100));
        g.fillRect(centerX - 1, centerY + 1, 4, 2);
    }

    private void drawOrange(Graphics2D g, int x, int y, int rainbowFrame) {
        int centerX = x;
        int centerY = y;
        int frame = rainbowFrame % 6;
        Color orangeColor = switch (frame) {
            case 0 -> new Color(255, 140, 0);
            case 1 -> new Color(255, 165, 0);
            case 2 -> new Color(255, 200, 0);
            case 3 -> new Color(255, 140, 0);
            case 4 -> new Color(255, 165, 0);
            default -> new Color(255, 200, 0);
        };
        g.setColor(new Color(0, 200, 0));
        g.fillRect(centerX, centerY - 3, 2, 1);
        g.setColor(orangeColor);
        g.fillRect(centerX - 2, centerY - 2, 6, 2);
        g.fillRect(centerX - 2, centerY, 6, 2);
        g.fillRect(centerX - 2, centerY + 2, 6, 2);
        g.fillRect(centerX - 2, centerY + 4, 6, 2);
        g.fillRect(centerX - 1, centerY + 5, 4, 1);
        g.setColor(new Color(255, 255, 200));
        g.fillRect(centerX, centerY, 2, 2);
    }

    private void renderGameOverToBuffer(Graphics2D g) {
        g.setFont(new Font("Monospaced", Font.BOLD, 14));
        FontMetrics fm = g.getFontMetrics();
        
        if (newHighScoreAchieved) {
            g.setColor(new Color(255, 215, 0));
            String text = "NEW HIGH SCORE!";
            int width = fm.stringWidth(text);
            g.drawString(text, (LOGICAL_WIDTH - width) / 2, 40);
            
            g.setColor(new Color(255, 255, 0));
            String score = String.valueOf(engine.getScore());
            width = fm.stringWidth(score);
            g.drawString(score, (LOGICAL_WIDTH - width) / 2, 60);
            
            g.setColor(new Color(255, 215, 0));
            String by = "by " + engine.getPlayerName();
            width = fm.stringWidth(by);
            g.drawString(by, (LOGICAL_WIDTH - width) / 2, 80);
        } else {
            g.setColor(new Color(255, 0, 0));
            String text = "GAME OVER";
            int width = fm.stringWidth(text);
            g.drawString(text, (LOGICAL_WIDTH - width) / 2, 40);
            
            g.setColor(Color.WHITE);
            String score = "SCORE: " + engine.getScore();
            width = fm.stringWidth(score);
            g.drawString(score, (LOGICAL_WIDTH - width) / 2, 60);
        }
        
        int highScore = highScoreManager.getHighScore();
        String highScorePlayer = highScoreManager.getHighScorePlayer();
        g.setColor(new Color(255, 215, 0));
        String high = "HIGH: " + highScore;
        int width = fm.stringWidth(high);
        g.drawString(high, (LOGICAL_WIDTH - width) / 2, 100);
        
        if (highScorePlayer != null && !highScorePlayer.isEmpty()) {
            String by = "by " + highScorePlayer;
            width = fm.stringWidth(by);
            g.drawString(by, (LOGICAL_WIDTH - width) / 2, 120);
        }
        
        g.setColor(Color.WHITE);
        String restart = "SPACE TO RESTART";
        width = fm.stringWidth(restart);
        g.drawString(restart, (LOGICAL_WIDTH - width) / 2, 140);
    }

    private void renderGameUI(Graphics2D g, GameEngine.GameState state) {
        if (state != GameEngine.GameState.PLAYING && state != GameEngine.GameState.PAUSED) return;

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("Monospaced", Font.BOLD, 24));
        
        int padding = 30;
        
        g.setColor(COLOR_ACCENT);
        String scoreText = "SCORE: " + engine.getScore();
        g.drawString(scoreText, padding, padding + 24);
        
        int highScore = highScoreManager.getHighScore();
        String highScorePlayer = highScoreManager.getHighScorePlayer();
        String highScoreText = "HIGH: " + highScore;
        if (highScorePlayer != null && !highScorePlayer.isEmpty()) {
            highScoreText += " (" + highScorePlayer + ")";
        }
        g.setColor(new Color(255, 215, 0));
        g.drawString(highScoreText, padding, padding + 54);

        List<Food> foods = engine.getRegularFoods();
        g.setFont(new Font("Monospaced", Font.PLAIN, 18));
        g.setColor(COLOR_TEXT_SECONDARY);
        g.drawString("🍎 x" + foods.size(), padding, padding + 90);

        if (speedBoostActive) {
            g.setColor(new Color(255, 255, 0));
            g.setFont(new Font("Monospaced", Font.BOLD, 20));
            g.drawString("BOOST!", padding, padding + 120);
        }

        drawPausePlayButton(g);
    }

    private void drawPausePlayButton(Graphics2D g) {
        Rectangle rect = (paused || engine.getState() == GameEngine.GameState.PAUSED) ? playButtonRect : pauseButtonRect;
        
        g.setColor(new Color(0x333333));
        g.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);
        g.setColor(COLOR_ACCENT);
        g.setStroke(new BasicStroke(2));
        g.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);
        
        if (paused || engine.getState() == GameEngine.GameState.PAUSED) {
            g.setColor(COLOR_ACCENT);
            int[] xPoints = {rect.x + 18, rect.x + 18, rect.x + 32};
            int[] yPoints = {rect.y + 15, rect.y + 35, rect.y + 25};
            g.fillPolygon(xPoints, yPoints, 3);
        } else {
            g.setColor(COLOR_ACCENT);
            g.fillRect(rect.x + 18, rect.y + 15, 4, 20);
            g.fillRect(rect.x + 28, rect.y + 15, 4, 20);
        }
    }

    private void renderPauseOverlay(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, getWidth(), getHeight());
        
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(new Font("Monospaced", Font.BOLD, 64));
        FontMetrics fm = g.getFontMetrics();
        String pausedText = "PAUSED";
        int width = fm.stringWidth(pausedText);
        g.setColor(Color.WHITE);
        g.drawString(pausedText, (getWidth() - width) / 2, getHeight() / 2 - 20);
        
        g.setFont(new Font("Monospaced", Font.PLAIN, 24));
        fm = g.getFontMetrics();
        String instruction = "Press SPACE or click PLAY to continue";
        width = fm.stringWidth(instruction);
        g.setColor(COLOR_TEXT_SECONDARY);
        g.drawString(instruction, (getWidth() - width) / 2, getHeight() / 2 + 40);
        
        g.setFont(new Font("Monospaced", Font.PLAIN, 20));
        fm = g.getFontMetrics();
        String score = "Current Score: " + engine.getScore();
        width = fm.stringWidth(score);
        g.setColor(COLOR_ACCENT);
        g.drawString(score, (getWidth() - width) / 2, getHeight() / 2 + 80);
    }

    private void drawTextWithShadow(Graphics2D g, String text, int x, int y) {
        Color originalColor = g.getColor();
        g.setColor(new Color(0, 0, 0, 180));
        g.drawString(text, x + 3, y + 3);
        g.setColor(originalColor);
        g.drawString(text, x, y);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        pressedKeys.add(keyCode);

        if (engine.getState() == GameEngine.GameState.NAME_INPUT) {
            if (keyCode == KeyEvent.VK_ENTER) {
                String name = engine.getPlayerName();
                if (name == null || name.trim().isEmpty()) {
                    engine.setPlayerName("Player");
                }
                engine.setNameAndStart();
                paused = false;
                gameTimer.setDelay(engine.getTickInterval());
                requestFocus();
                repaint();
            } else if (keyCode == KeyEvent.VK_BACK_SPACE) {
                engine.appendToPlayerName('\b');
                repaint();
            }
            return;
        }

        if (keyCode == KeyEvent.VK_SPACE) {
            switch (engine.getState()) {
                case MENU, GAME_OVER -> {
                    newHighScoreAchieved = false;
                    engine.startGame();
                    gameTimer.setDelay(engine.getTickInterval());
                }
                case PLAYING -> {
                    paused = true;
                    engine.togglePause();
                    repaint();
                }
                case PAUSED -> {
                    paused = false;
                    engine.togglePause();
                    repaint();
                }
                default -> {}
            }
            return;
        }

        Direction direction = switch (keyCode) {
            case KeyEvent.VK_UP -> Direction.UP;
            case KeyEvent.VK_DOWN -> Direction.DOWN;
            case KeyEvent.VK_LEFT -> Direction.LEFT;
            case KeyEvent.VK_RIGHT -> Direction.RIGHT;
            default -> null;
        };

        if (direction != null && !paused && engine.getState() == GameEngine.GameState.PLAYING) {
            engine.requestDirectionChange(direction);
            if (!speedBoostActive) {
                speedBoostActive = true;
                gameTimer.setDelay(boostDelay);
            }
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int keyCode = e.getKeyCode();
        pressedKeys.remove(keyCode);

        boolean hasArrowKey = pressedKeys.contains(KeyEvent.VK_UP) || 
                             pressedKeys.contains(KeyEvent.VK_DOWN) ||
                             pressedKeys.contains(KeyEvent.VK_LEFT) ||
                             pressedKeys.contains(KeyEvent.VK_RIGHT);

        if (speedBoostActive && !hasArrowKey) {
            speedBoostActive = false;
            gameTimer.setDelay(normalDelay);
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        if (engine.getState() == GameEngine.GameState.NAME_INPUT) {
            char c = e.getKeyChar();
            if (c != '\n' && c != '\r') {
                engine.appendToPlayerName(c);
                repaint();
            }
        }
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        if (engine.getState() == GameEngine.GameState.PLAYING && !paused) {
            Point mousePos = e.getPoint();
            engine.calculateDirectionFromMouse(mousePos, PANEL_WIDTH, PANEL_HEIGHT);
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        mouseMoved(e);
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        Point click = e.getPoint();
        if (pauseButtonRect.contains(click) || playButtonRect.contains(click)) {
            if (engine.getState() == GameEngine.GameState.PLAYING || engine.getState() == GameEngine.GameState.PAUSED) {
                paused = !paused;
                engine.togglePause();
                repaint();
            }
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {}

    @Override
    public void mouseReleased(MouseEvent e) {}

    @Override
    public void mouseEntered(MouseEvent e) {}

    @Override
    public void mouseExited(MouseEvent e) {}

    public void updateTimerInterval() {
        if (gameTimer != null) {
            normalDelay = engine.getTickInterval();
            boostDelay = normalDelay / 2;
            if (!speedBoostActive) {
                gameTimer.setDelay(normalDelay);
            }
        }
    }

    private void checkAndSaveHighScore() {
        int currentScore = engine.getScore();
        if (highScoreManager.isNewHighScore(currentScore)) {
            highScoreManager.saveHighScore(currentScore, engine.getPlayerName());
            newHighScoreAchieved = true;
        }
    }
}
