package se233.project2.utils;

/**
 * Game constants
 */
public class Constants {
    // Screen dimensions
    public static final int SCREEN_WIDTH = 1024;
    public static final int SCREEN_HEIGHT = 600;

    // Ground position
    public static final double GROUND_Y = 500;

    // Player constants
    public static final double PLAYER_SPAWN_X = 100;
    public static final double PLAYER_SPAWN_Y = GROUND_Y;
    public static final double PLAYER_SPEED = 5.0;
    public static final double PLAYER_JUMP_FORCE = -15.0;
    public static final double GRAVITY = 0.8;

    // Bullet constants
    public static final double BULLET_SPEED = 10.0;
    public static final int BULLET_DAMAGE = 1;

    // Boss constants
    public static final int BOSS1_HEALTH = 100;
    public static final int BOSS2_HEALTH = 150;
    public static final int BOSS3_HEALTH = 200;

    // Score constants
    public static final int SCORE_HIT_BOSS1 = 10;
    public static final int SCORE_HIT_BOSS2 = 15;
    public static final int SCORE_HIT_BOSS3 = 20;
    public static final int SCORE_DEFEAT_BOSS1 = 500;
    public static final int SCORE_DEFEAT_BOSS2 = 800;
    public static final int SCORE_DEFEAT_BOSS3 = 1500;

    // Game settings
    public static final int INITIAL_LIVES = 3;
    public static final int TARGET_FPS = 60;
    public static final long FRAME_TIME = 1_000_000_000 / TARGET_FPS; // nanoseconds

    // Animation settings
    public static final int EXPLOSION_FRAMES = 20;
    public static final double EXPLOSION_SIZE = 40.0;

    // Private constructor to prevent instantiation
    private Constants() {
        throw new AssertionError("Cannot instantiate Constants class");
    }
}
