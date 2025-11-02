// PlayerDeadException.java
package se233.project2.model.exception;

/**
 * Exception thrown when player dies
 */
public class PlayerDeadException extends GameException {
    public PlayerDeadException(String message) {
        super(message);
    }
}
