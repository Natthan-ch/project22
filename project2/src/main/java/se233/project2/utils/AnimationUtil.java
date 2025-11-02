package se233.project2.utils;

/**
 * Utility class for animation helpers
 */
public class AnimationUtil {

    /**
     * Linear interpolation between two values
     */
    public static double lerp(double start, double end, double t) {
        return start + (end - start) * t;
    }

    /**
     * Clamp value between min and max
     */
    public static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    /**
     * Ease in (slow start)
     */
    public static double easeIn(double t) {
        return t * t;
    }

    /**
     * Ease out (slow end)
     */
    public static double easeOut(double t) {
        return 1 - (1 - t) * (1 - t);
    }

    /**
     * Ease in-out (slow start and end)
     */
    public static double easeInOut(double t) {
        if (t < 0.5) {
            return 2 * t * t;
        } else {
            return 1 - 2 * (1 - t) * (1 - t);
        }
    }

    /**
     * Bounce easing
     */
    public static double bounce(double t) {
        if (t < 0.5) {
            return 8 * Math.pow(2, 8 * (t - 1)) * Math.abs(Math.sin(t * Math.PI * 7));
        } else {
            return 1 - 8 * Math.pow(2, -8 * t) * Math.abs(Math.sin(t * Math.PI * 7));
        }
    }

    /**
     * Calculate sprite frame based on animation time
     */
    public static int getSpriteFrame(int currentFrame, int totalFrames, int fps) {
        return (currentFrame / fps) % totalFrames;
    }

    /**
     * Get normalized progress (0.0 to 1.0) from frame count
     */
    public static double getProgress(int currentFrame, int totalFrames) {
        return clamp((double) currentFrame / totalFrames, 0.0, 1.0);
    }

    /**
     * Check if animation is finished
     */
    public static boolean isAnimationComplete(int currentFrame, int totalFrames) {
        return currentFrame >= totalFrames;
    }

    /**
     * Ping-pong animation (goes forward then backward)
     */
    public static int getPingPongFrame(int currentFrame, int totalFrames) {
        int frame = currentFrame % (totalFrames * 2);
        if (frame >= totalFrames) {
            return totalFrames * 2 - frame - 1;
        }
        return frame;
    }

    /**
     * Calculate shake offset for screen shake effect
     */
    public static double getShakeOffset(int intensity, double time) {
        return intensity * Math.sin(time * 50) * Math.exp(-time * 5);
    }

    /**
     * Calculate flash alpha for hit flash effect
     */
    public static double getFlashAlpha(int frame, int duration) {
        double progress = (double) frame / duration;
        return Math.max(0, 1 - progress);
    }

    /**
     * Private constructor to prevent instantiation
     */
    private AnimationUtil() {
        throw new AssertionError("Cannot instantiate AnimationUtil class");
    }
}
