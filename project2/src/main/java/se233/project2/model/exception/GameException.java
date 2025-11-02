// GameException.java
package se233.project2.model.exception;

/**
 * Base exception for all game-related exceptions
 */
public class GameException extends Exception {
    public GameException(String message) {
        super(message);
    }

    public GameException(String message, Throwable cause) {
        super(message, cause);
    }
}

