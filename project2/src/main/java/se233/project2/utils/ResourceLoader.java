package se233.project2.utils;

import javafx.scene.image.Image;
import se233.project2.unit.GameLogger;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class for loading game resources (images, sprites)
 */
public class ResourceLoader {
    private static final GameLogger logger = GameLogger.getInstance();
    private static final Map<String, Image> imageCache = new HashMap<>();

    /**
     * Load an image from resources
     */
    public static Image loadImage(String path) {
        // Check cache first
        if (imageCache.containsKey(path)) {
            return imageCache.get(path);
        }

        try {
            InputStream stream = ResourceLoader.class.getResourceAsStream(path);
            if (stream != null) {
                Image image = new Image(stream);
                imageCache.put(path, image);
                logger.logDebug("Loaded image: " + path);
                return image;
            } else {
                logger.logWarning("Image not found: " + path);
                return createPlaceholderImage();
            }
        } catch (Exception e) {
            logger.logError("Failed to load image " + path + ": " + e.getMessage());
            return createPlaceholderImage();
        }
    }

    /**
     * Load player sprite
     */
    public static Image loadPlayerSprite() {
        return loadImage("/images/player/player_sprite.png");
    }

    /**
     * Load boss sprite
     */
    public static Image loadBossSprite(int bossNumber) {
        return loadImage("/images/bosses/boss" + bossNumber + ".png");
    }

    /**
     * Load bullet sprite
     */
    public static Image loadBulletSprite(boolean isPlayerBullet) {
        String type = isPlayerBullet ? "player" : "enemy";
        return loadImage("/images/bullets/" + type + "_bullet.png");
    }

    /**
     * Load explosion sprite
     */
    public static Image loadExplosionSprite() {
        return loadImage("/images/effects/explosion.png");
    }

    /**
     * Load background image
     */
    public static Image loadBackground(int stageNumber) {
        return loadImage("/images/backgrounds/stage" + stageNumber + "_bg.png");
    }

    /**
     * Create a placeholder image for missing resources
     */
    private static Image createPlaceholderImage() {
        // Return a small transparent image as placeholder
        // In a real implementation, you might create a colored rectangle
        try {
            return new Image(ResourceLoader.class.getResourceAsStream("/images/placeholder.png"));
        } catch (Exception e) {
            return null; // Fallback to null if even placeholder is missing
        }
    }

    /**
     * Clear image cache (for memory management)
     */
    public static void clearCache() {
        imageCache.clear();
        logger.logInfo("Image cache cleared");
    }

    /**
     * Get cache size
     */
    public static int getCacheSize() {
        return imageCache.size();
    }

    /**
     * Preload all game images
     */
    public static void preloadImages() {
        logger.logInfo("Preloading game images...");

        // Preload player
        loadPlayerSprite();

        // Preload bosses
        for (int i = 1; i <= 3; i++) {
            loadBossSprite(i);
        }

        // Preload bullets
        loadBulletSprite(true);
        loadBulletSprite(false);

        // Preload effects
        loadExplosionSprite();

        // Preload backgrounds
        for (int i = 1; i <= 3; i++) {
            loadBackground(i);
        }

        logger.logInfo("Preloading complete. Cached images: " + getCacheSize());
    }
}