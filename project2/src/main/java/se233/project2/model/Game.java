package se233.project2.model;

import se233.project2.unit.GameLogger;
import se233.project2.model.exception.GameException;
import se233.project2.model.exception.OutOfLivesException;


import java.util.ArrayList;
import java.util.List;

/**
 * Main game model that manages game state
 */
public class Game {
    private int lives;
    private int score;
    private int currentStageIndex;
    private List<GameStage> stages;
    private ScoreManager scoreManager;
    private GameLogger logger;

    private static final int INITIAL_LIVES = 3;

    public Game() {
        this.lives = INITIAL_LIVES;
        this.score = 0;
        this.currentStageIndex = 0;
        this.stages = new ArrayList<>();
        this.scoreManager = new ScoreManager();
        this.logger = GameLogger.getInstance();

        initializeStages();
    }

    /**
     * Initialize all game stages
     */
    private void initializeStages() {
        // Stage 1 - Defense Wall
        stages.add(new GameStage(1, "Defense Wall"));

        // Stage 2 - Java
        stages.add(new GameStage(2, "Java"));

        // Stage 3 - The Core
        stages.add(new GameStage(3, "The Core"));

        logger.logInfo("Initialized " + stages.size() + " stages");
    }

    /**
     * Start a new game
     */
    public void startNewGame() {
        lives = INITIAL_LIVES;
        score = 0;
        currentStageIndex = 0;

        // Initialize first stage
        if (!stages.isEmpty()) {
            stages.get(0).initialize();
        }

        logger.logInfo("New game started");
    }

    /**
     * Add score
     */
    public void addScore(int points) {
        score += points;
        scoreManager.addScore(points);
        logger.logDebug("Score added: +" + points + " = " + score);
    }

    /**
     * Lose a life
     */
    public void loseLife() throws OutOfLivesException {
        lives--;
        logger.logInfo("Life lost. Remaining lives: " + lives);

        if (lives <= 0) {
            logger.logInfo("Out of lives - Game Over");
            throw new OutOfLivesException("No lives remaining");
        }
    }

    /**
     * Gain a life (bonus)
     */
    public void gainLife() {
        lives++;
        logger.logInfo("Life gained! Total lives: " + lives);
    }

    /**
     * Move to next stage
     */
    public void nextStage() {
        if (hasNextStage()) {
            currentStageIndex++;
            stages.get(currentStageIndex).initialize();
            logger.logInfo("Advanced to stage " + (currentStageIndex + 1));
        }
    }

    /**
     * Check if there's a next stage
     */
    public boolean hasNextStage() {
        return currentStageIndex < stages.size() - 1;
    }

    /**
     * Get current stage
     */
    public GameStage getCurrentStage() {
        if (currentStageIndex >= 0 && currentStageIndex < stages.size()) {
            return stages.get(currentStageIndex);
        }
        return null;
    }

    /**
     * Get current stage number (1-indexed for display)
     */
    public int getCurrentStageNumber() {
        return currentStageIndex + 1;
    }

    /**
     * Check if game is over
     */
    public boolean isGameOver() {
        return lives <= 0;
    }

    /**
     * Check if game is won (all stages completed)
     */
    public boolean isGameWon() {
        if (currentStageIndex >= stages.size() - 1) {
            GameStage lastStage = stages.get(stages.size() - 1);
            Boss boss = lastStage.getCurrentBoss();
            return boss != null && !boss.isAlive();
        }
        return false;
    }

    // Getters
    public int getLives() { return lives; }
    public int getScore() { return score; }
    public int getTotalStages() { return stages.size(); }
    public ScoreManager getScoreManager() { return scoreManager; }
}
