package se233.project2.unit;

import javafx.scene.media.AudioClip;
import se233.project2.unit.GameLogger;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Singleton sound manager for playing game sound effects
 */
public class SoundManager {
    private static SoundManager instance;
    private Map<String, AudioClip> soundCache;
    private boolean soundEnabled;
    private double volume;
    private GameLogger logger;

    // Sound file names
    private static final String SHOOT_SOUND = "shoot.wav";
    private static final String EXPLODE_SOUND = "explode.wav";
    private static final String DIE_SOUND = "die.wav";
    private static final String JUMP_SOUND = "jump.wav";
    private static final String HIT_SOUND = "hit.wav";

    private SoundManager() {
        this.soundCache = new HashMap<>();
        this.soundEnabled = true;
        this.volume = 0.5; // 50% volume by default
        this.logger = GameLogger.getInstance();
        loadSounds();
    }

    /**
     * Get singleton instance
     */
    public static SoundManager getInstance() {
        if (instance == null) {
            instance = new SoundManager();
        }
        return instance;
    }

    /**
     * Load all sound files
     */
    private void loadSounds() {
        try {
            loadSound("shoot", SHOOT_SOUND);
            loadSound("explode", EXPLODE_SOUND);
            loadSound("die", DIE_SOUND);
            loadSound("jump", JUMP_SOUND);
            loadSound("hit", HIT_SOUND);

            logger.logInfo("Sound files loaded successfully");
        } catch (Exception e) {
            logger.logError("Failed to load some sound files: " + e.getMessage());
            // Continue without sounds
        }
    }

    /**
     * Load a single sound file
     */
    private void loadSound(String name, String fileName) {
        try {
            URL soundURL = getClass().getResource("/sounds/" + fileName);
            if (soundURL != null) {
                AudioClip clip = new AudioClip(soundURL.toString());
                clip.setVolume(volume);
                soundCache.put(name, clip);
                logger.logDebug("Loaded sound: " + name);
            } else {
                logger.logWarning("Sound file not found: " + fileName);
                // Create a dummy silent clip to prevent null checks
                createDummyClip(name);
            }
        } catch (Exception e) {
            logger.logWarning("Failed to load sound " + name + ": " + e.getMessage());
            createDummyClip(name);
        }
    }

    /**
     * Create a dummy silent clip for missing sounds
     */
    private void createDummyClip(String name) {
        // Create a minimal audio clip that does nothing
        // This prevents null pointer exceptions
        soundCache.put(name, null);
    }

    /**
     * Play a sound by name
     */
    private void playSound(String name) {
        if (!soundEnabled) {
            return;
        }

        AudioClip clip = soundCache.get(name);
        if (clip != null) {
            try {
                // Stop if already playing (for rapid fire sounds)
                clip.stop();
                clip.play();
            } catch (Exception e) {
                logger.logWarning("Error playing sound " + name + ": " + e.getMessage());
            }
        }
    }

    /**
     * Play shoot sound
     */
    public void playShoot() {
        playSound("shoot");
    }

    /**
     * Play explosion sound
     */
    public void playExplosion() {
        playSound("explode");
    }

    /**
     * Play death sound
     */
    public void playDeath() {
        playSound("die");
    }

    /**
     * Play jump sound
     */
    public void playJump() {
        playSound("jump");
    }

    /**
     * Play hit sound
     */
    public void playHit() {
        playSound("hit");
    }

    /**
     * Enable or disable all sounds
     */
    public void setSoundEnabled(boolean enabled) {
        this.soundEnabled = enabled;
        logger.logInfo("Sound " + (enabled ? "enabled" : "disabled"));
    }

    /**
     * Check if sound is enabled
     */
    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    /**
     * Set volume (0.0 to 1.0)
     */
    public void setVolume(double volume) {
        this.volume = Math.max(0.0, Math.min(1.0, volume));

        // Update volume for all loaded sounds
        for (AudioClip clip : soundCache.values()) {
            if (clip != null) {
                clip.setVolume(this.volume);
            }
        }

        logger.logInfo(String.format("Volume set to %.0f%%", this.volume * 100));
    }

    /**
     * Get current volume
     */
    public double getVolume() {
        return volume;
    }

    /**
     * Stop all currently playing sounds
     */
    public void stopAllSounds() {
        for (AudioClip clip : soundCache.values()) {
            if (clip != null) {
                clip.stop();
            }
        }
    }

    /**
     * Cleanup resources
     */
    public void cleanup() {
        stopAllSounds();
        soundCache.clear();
        logger.logInfo("Sound manager cleaned up");
    }
}
