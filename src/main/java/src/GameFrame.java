package src;

import java.awt.*;
import javax.swing.*;

// Main game window frame
public class GameFrame extends JFrame {
    private final GamePanel gamePanel;
    private final HighScoreManager highScoreManager;

    public GameFrame() {
        setTitle("Snake Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        highScoreManager = new HighScoreManager();
        
        GameEngine engine = new GameEngine(100, 75);
        gamePanel = new GamePanel(engine, highScoreManager);

        add(gamePanel);
        pack();
        setLocationRelativeTo(null);
        gamePanel.requestFocusInWindow();
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
                System.err.println("Could not set look and feel: " + e.getMessage());
            }

            GameFrame frame = new GameFrame();
            frame.setVisible(true);
        });
    }
}

