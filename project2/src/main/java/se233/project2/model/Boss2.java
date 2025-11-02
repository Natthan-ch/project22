package se233.project2.model;

import se233.project2.utils.Constants;

/**
 * Boss 2 - Java (Flying Boss)
 * A flying enemy that moves up and down while shooting at the player
 */
public class Boss2 extends Boss {
    private static final int MAX_HEALTH = 70;
    private static final int HIT_SCORE = 15;
    private static final int DEFEAT_SCORE = 800;
    private static final double BOSS_WIDTH = 100;
    private static final double BOSS_HEIGHT = 100;

    private double targetY;
    private double moveSpeed;
    private int moveTimer;
    private Player player; // Reference to track player position

    public Boss2(Player player) {
        super(
                Constants.SCREEN_WIDTH - BOSS_WIDTH - 100,
                Constants.SCREEN_HEIGHT / 2 - BOSS_HEIGHT / 2,
                BOSS_WIDTH,
                BOSS_HEIGHT,
                MAX_HEALTH,
                HIT_SCORE,
                DEFEAT_SCORE
        );
        this.player = player;
        this.spriteSheet = "boss2_java.png";
        this.attackCooldown = 80;
        this.targetY = y;
        this.moveSpeed = 2.0;
        this.moveTimer = 0;
    }

    @Override
    public String getBossName() {
        return "Java";
    }

    @Override
    protected void updateBehavior() {
        moveTimer++;

        // Movement pattern - sine wave
        if (moveTimer % 120 == 0) {
            // Pick new target Y every 2 seconds
            targetY = 100 + Math.random() * (Constants.GROUND_Y - BOSS_HEIGHT - 200);
        }

        // Move towards target Y
        if (Math.abs(y - targetY) > 5) {
            if (y < targetY) {
                velocityY = moveSpeed;
            } else {
                velocityY = -moveSpeed;
            }
        } else {
            velocityY = 0;
        }

        // Horizontal movement based on phase
        switch (phase) {
            case 1:
                velocityX = 0; // Stationary
                attackCooldown = 150;
                break;
            case 2:
                // Slow horizontal movement
                velocityX = Math.sin(moveTimer * 0.02) * 1.5;
                attackCooldown = 100;
                break;
            case 3:
                // Fast erratic movement
                velocityX = Math.sin(moveTimer * 0.05) * 3;
                moveSpeed = 3.0;
                attackCooldown = 80;
                break;
        }

        // Keep boss on screen
        if (x < Constants.SCREEN_WIDTH * 0.6) {
            x = Constants.SCREEN_WIDTH * 0.6;
            velocityX = Math.abs(velocityX);
        }
        if (x > Constants.SCREEN_WIDTH - width - 50) {
            x = Constants.SCREEN_WIDTH - width - 50;
            velocityX = -Math.abs(velocityX);
        }

        if (y < 50) {
            y = 50;
            velocityY = Math.abs(velocityY);
        }
        if (y > Constants.GROUND_Y - height) {
            y = Constants.GROUND_Y - height;
            velocityY = -Math.abs(velocityY);
        }

        if (state == BossState.HURT) {
            state = BossState.ATTACKING;
        }
    }

    @Override
    public Bullet attack() {
        if (!canAttack()) {
            return null;
        }

        resetCooldown();
        state = BossState.ATTACKING;

        // Calculate direction to player
        double dx = player.getCenterX() - getCenterX();
        double dy = player.getCenterY() - getCenterY();
        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 0) {
            dx /= distance;
            dy /= distance;
        }

        double bulletSpeed = 5.0 + (3 - phase) * -1.0; // Faster in later phases

        Bullet bullet = new Bullet(
                x,
                y + height / 2,
                dx * bulletSpeed,
                dy * bulletSpeed,
                false
        );
        bullet.setDamage(1);

        return bullet;
    }
}