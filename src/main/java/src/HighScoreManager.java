package src;

import java.io.*;
import java.nio.file.*;

// Manages high score persistence and retrieval
public class HighScoreManager {
    private static final String FILE_PATH = "highscore.txt";
    private int highScore;
    private String highScorePlayer;

    public HighScoreManager() {
        this.highScore = 0;
        this.highScorePlayer = "Player";
        this.loadHighScore();
    }

    private void loadHighScore() {
        try {
            Path path = Paths.get(FILE_PATH);
            if (Files.exists(path)) {
                String content = Files.readString(path).trim();
                if (!content.isEmpty()) {
                    String[] parts = content.split(",", 2);
                    if (parts.length == 2) {
                        highScore = Integer.parseInt(parts[0]);
                        highScorePlayer = parts[1].trim();
                        if (highScorePlayer.isEmpty()) {
                            highScorePlayer = "Player";
                        }
                    }
                }
            }
        } catch (NumberFormatException | IOException e) {
            highScore = 0;
            highScorePlayer = "Player";
        }
    }

    public void saveHighScore(int score, String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) {
            playerName = "Player";
        }
        try {
            String content = score + "," + playerName.trim();
            Files.writeString(Paths.get(FILE_PATH), content);
            highScore = score;
            highScorePlayer = playerName.trim();
        } catch (IOException e) {
            System.err.println("Failed to save high score: " + e.getMessage());
        }
    }

    public boolean isNewHighScore(int score) {
        return score > highScore;
    }

    public int getHighScore() {
        return highScore;
    }

    public String getHighScorePlayer() {
        return highScorePlayer;
    }
}

