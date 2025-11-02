package se233.project2.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages scoring system and high scores
 */
public class ScoreManager {
    private int currentScore;
    private List<Integer> highScores;
    private static final int MAX_HIGH_SCORES = 10;

    public ScoreManager() {
        this.currentScore = 0;
        this.highScores = new ArrayList<>();
        loadHighScores();
    }

    /**
     * Add points to current score
     */
    public void addScore(int points) {
        currentScore += points;
    }

    /**
     * Reset current score
     */
    public void resetScore() {
        currentScore = 0;
    }

    /**
     * Submit current score as a high score
     */
    public boolean submitHighScore() {
        if (currentScore > 0) {
            highScores.add(currentScore);
            Collections.sort(highScores, Collections.reverseOrder());

            // Keep only top scores
            if (highScores.size() > MAX_HIGH_SCORES) {
                highScores = highScores.subList(0, MAX_HIGH_SCORES);
            }

            saveHighScores();
            return true;
        }
        return false;
    }

    /**
     * Check if current score is a high score
     */
    public boolean isHighScore() {
        if (highScores.isEmpty() || highScores.size() < MAX_HIGH_SCORES) {
            return currentScore > 0;
        }
        return currentScore > highScores.get(highScores.size() - 1);
    }

    /**
     * Get rank of current score (1-based, 0 if not a high score)
     */
    public int getCurrentScoreRank() {
        if (!isHighScore()) return 0;

        int rank = 1;
        for (int score : highScores) {
            if (currentScore > score) {
                return rank;
            }
            rank++;
        }
        return rank;
    }

    /**
     * Load high scores (placeholder - would load from file)
     */
    private void loadHighScores() {
        // TODO: Load from file or database
        // For now, add some default scores
        highScores.add(5000);
        highScores.add(3000);
        highScores.add(1000);
    }

    /**
     * Save high scores (placeholder - would save to file)
     */
    private void saveHighScores() {
        // TODO: Save to file or database
    }

    // Getters
    public int getCurrentScore() { return currentScore; }
    public List<Integer> getHighScores() { return new ArrayList<>(highScores); }
    public int getHighScore() {
        return highScores.isEmpty() ? 0 : highScores.get(0);
    }
}