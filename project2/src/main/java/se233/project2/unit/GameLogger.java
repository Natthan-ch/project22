package se233.project2.unit;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Singleton logger for game events
 * Logs to both console and file
 */
public class GameLogger {
    private static GameLogger instance;
    private BufferedWriter fileWriter;
    private String logFilePath;
    private LogLevel currentLogLevel;
    private DateTimeFormatter timeFormatter;

    public enum LogLevel {
        DEBUG(0),
        INFO(1),
        WARNING(2),
        ERROR(3);

        private final int level;

        LogLevel(int level) {
            this.level = level;
        }

        public int getLevel() {
            return level;
        }
    }

    private GameLogger() {
        this.logFilePath = "logs/game.log";
        this.currentLogLevel = LogLevel.INFO;
        this.timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        initializeLogger();
    }

    /**
     * Get singleton instance
     */
    public static GameLogger getInstance() {
        if (instance == null) {
            instance = new GameLogger();
        }
        return instance;
    }

    /**
     * Initialize the logger and create log file
     */
    private void initializeLogger() {
        try {
            // Create logs directory if it doesn't exist
            File logDir = new File("logs");
            if (!logDir.exists()) {
                logDir.mkdirs();
            }

            // Create or append to log file
            File logFile = new File(logFilePath);
            fileWriter = new BufferedWriter(new FileWriter(logFile, true));

            // Write session start
            writeToFile("=".repeat(80));
            writeToFile("NEW GAME SESSION STARTED: " + getCurrentTimestamp());
            writeToFile("=".repeat(80));

        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }

    /**
     * Log debug message
     */
    public void logDebug(String message) {
        log(LogLevel.DEBUG, message);
    }

    /**
     * Log info message
     */
    public void logInfo(String message) {
        log(LogLevel.INFO, message);
    }

    /**
     * Log warning message
     */
    public void logWarning(String message) {
        log(LogLevel.WARNING, message);
    }

    /**
     * Log error message
     */
    public void logError(String message) {
        log(LogLevel.ERROR, message);
    }

    /**
     * Log exception with stack trace
     */
    public void logException(String message, Exception e) {
        log(LogLevel.ERROR, message + ": " + e.getMessage());

        // Log stack trace
        for (StackTraceElement element : e.getStackTrace()) {
            log(LogLevel.ERROR, "  at " + element.toString());
        }
    }

    /**
     * Main logging method
     */
    private void log(LogLevel level, String message) {
        // Check if this log level should be displayed
        if (level.getLevel() < currentLogLevel.getLevel()) {
            return;
        }

        String timestamp = getCurrentTimestamp();
        String logMessage = String.format("[%s] [%s] %s",
                timestamp, level.name(), message);

        // Log to console
        System.out.println(logMessage);

        // Log to file
        writeToFile(logMessage);
    }

    /**
     * Write message to log file
     */
    private void writeToFile(String message) {
        try {
            if (fileWriter != null) {
                fileWriter.write(message);
                fileWriter.newLine();
                fileWriter.flush(); // Flush immediately for real-time logging
            }
        } catch (IOException e) {
            System.err.println("Failed to write to log file: " + e.getMessage());
        }
    }

    /**
     * Get current timestamp
     */
    private String getCurrentTimestamp() {
        return LocalDateTime.now().format(timeFormatter);
    }

    /**
     * Set log level threshold
     */
    public void setLogLevel(LogLevel level) {
        this.currentLogLevel = level;
        logInfo("Log level changed to: " + level.name());
    }

    /**
     * Log player movement
     */
    public void logPlayerMovement(double x, double y) {
        logDebug(String.format("Player moved to (%.2f, %.2f)", x, y));
    }

    /**
     * Log player action
     */
    public void logPlayerAction(String action) {
        logInfo("Player action: " + action);
    }

    /**
     * Log score change
     */
    public void logScoreChange(int oldScore, int newScore, int delta) {
        logInfo(String.format("Score: %d -> %d (+%d)", oldScore, newScore, delta));
    }

    /**
     * Log boss action
     */
    public void logBossAction(String bossName, String action) {
        logInfo(String.format("[%s] %s", bossName, action));
    }

    /**
     * Log collision
     */
    public void logCollision(String entity1, String entity2) {
        logDebug(String.format("Collision: %s <-> %s", entity1, entity2));
    }

    /**
     * Close the logger and release resources
     */
    public void close() {
        try {
            if (fileWriter != null) {
                writeToFile("=".repeat(80));
                writeToFile("GAME SESSION ENDED: " + getCurrentTimestamp());
                writeToFile("=".repeat(80));
                fileWriter.close();
            }
        } catch (IOException e) {
            System.err.println("Failed to close logger: " + e.getMessage());
        }
    }

    /**
     * Get log file path
     */
    public String getLogFilePath() {
        return logFilePath;
    }
}