package se233.project2.controller;

import javafx.event.EventHandler;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashSet;
import java.util.Set;

/**
 * Controller for handling keyboard input
 * Tracks which keys are currently pressed
 */
public class InputController {
    private Set<KeyCode> pressedKeys;
    private Set<KeyCode> justPressedKeys;
    private Set<KeyCode> justReleasedKeys;

    public InputController() {
        this.pressedKeys = new HashSet<>();
        this.justPressedKeys = new HashSet<>();
        this.justReleasedKeys = new HashSet<>();
    }

    /**
     * Get the key pressed event handler
     * Attach this to scene's onKeyPressed
     */
    public EventHandler<KeyEvent> getKeyPressedHandler() {
        return event -> {
            KeyCode code = event.getCode();

            // Only mark as just pressed if it wasn't already pressed
            if (!pressedKeys.contains(code)) {
                justPressedKeys.add(code);
            }

            pressedKeys.add(code);
        };
    }

    /**
     * Get the key released event handler
     * Attach this to scene's onKeyReleased
     */
    public EventHandler<KeyEvent> getKeyReleasedHandler() {
        return event -> {
            KeyCode code = event.getCode();
            pressedKeys.remove(code);
            justPressedKeys.remove(code);
            justReleasedKeys.add(code);
        };
    }

    /**
     * Check if a key is currently pressed
     */
    public boolean isPressed(KeyCode key) {
        return pressedKeys.contains(key);
    }

    /**
     * Check if a key was just pressed this frame
     * Useful for single-press actions like jumping
     */
    public boolean isJustPressed(KeyCode key) {
        return justPressedKeys.contains(key);
    }

    /**
     * Check if a key was just released this frame
     */
    public boolean isJustReleased(KeyCode key) {
        return justReleasedKeys.contains(key);
    }

    /**
     * Check if any of the given keys are pressed
     */
    public boolean isAnyPressed(KeyCode... keys) {
        for (KeyCode key : keys) {
            if (pressedKeys.contains(key)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Clear the "just pressed" and "just released" states
     * Should be called at the end of each frame
     */
    public void clearFrameStates() {
        justPressedKeys.clear();
        justReleasedKeys.clear();
    }

    /**
     * Clear all input states
     * Useful when switching scenes or pausing
     */
    public void clearAll() {
        pressedKeys.clear();
        justPressedKeys.clear();
        justReleasedKeys.clear();
    }

    /**
     * Get all currently pressed keys
     */
    public Set<KeyCode> getPressedKeys() {
        return new HashSet<>(pressedKeys);
    }

    /**
     * Check if no keys are pressed
     */
    public boolean isIdle() {
        return pressedKeys.isEmpty();
    }
}