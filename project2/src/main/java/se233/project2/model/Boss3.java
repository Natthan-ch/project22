package se233.project2.model;

import se233.project2.utils.Constants;
import java.util.ArrayList;
import java.util.List;

/**
 * Boss 3 - The Core (Custom Boss)
 * A powerful final boss with rotating shield and spiral attack patterns
 */
public class Boss3 extends Boss {
    private static final int MAX_HEALTH = 200;
    private static final int HIT_SCORE = 20;
    private static final int DEFEAT_SCORE = 1500;
    private static final double BOSS_WIDTH = 120;
    private static final double BOSS_HEIGHT = 120;

    private double rotation;
    private int attackPattern;
    private int burstCounter;
    private boolean shieldActive;
    private int shieldTimer;

    public Boss3() {
        super(
                Constants.SCREEN_WIDTH / 2 - BOSS_WIDTH / 2,
                150,
                BOSS_WIDTH,
                BOSS_HEIGHT,
                MAX_HEALTH,
                HIT_SCORE,
                DEFEAT_SCORE
        );
        this.spriteSheet = "boss3_core.png";
        this.attackCooldown = 20;
        this.rotation = 0;
        this.attackPattern = 0;
        this.burstCounter = 0;
        this.shieldActive = false;
        this.shieldTimer = 0;
    }

    @Override
    public String getBossName() {
        return "The Core";
    }

    @Override
    protected void updateBehavior() {
        rotation += 3; // Constant rotation for visual effect

        // Shield mechanics
        if (shieldTimer > 0) {
            shieldTimer--;
            shieldActive = true;
        } else {
            shieldActive = false;
        }

        // Movement pattern - circular motion
        double centerX = Constants.SCREEN_WIDTH / 2;
        double centerY = 200;
        double radius = 50 + phase * 20;
        double angle = Math.toRadians(rotation * 0.5);

        double targetX = centerX + Math.cos(angle) * radius - width / 2;
        double targetY = centerY + Math.sin(angle) * radius - height / 2;

        velocityX = (targetX - x) * 0.1;
        velocityY = (targetY - y) * 0.1;

        // Change attack pattern periodically
        if (burstCounter > 0) {
            burstCounter--;
        } else {
            attackPattern = (attackPattern + 1) % 3;
            burstCounter = 180; // Change pattern every 3 seconds
        }

        // Activate shield in phase 3
        if (phase == 3 && !shieldActive && burstCounter % 60 == 0) {
            activateShield();
        }

        // Speed up attacks in later phases
        switch (phase) {
            case 1:
                attackCooldown = 25;
                break;
            case 2:
                attackCooldown = 18;
                break;
            case 3:
                attackCooldown = 12;
                break;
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

        Bullet bullet = null;

        switch (attackPattern) {
            case 0:
                // Spiral pattern
                bullet = createSpiralBullet();
                break;
            case 1:
                // Cross pattern
                bullet = createCrossBullet();
                break;
            case 2:
                // Ring pattern
                bullet = createRingBullet();
                break;
        }

        return bullet;
    }

    /**
     * Create a bullet in spiral pattern
     */
    private Bullet createSpiralBullet() {
        double angle = Math.toRadians(rotation * 5);
        double speed = 4.0;

        return new Bullet(
                getCenterX(),
                getCenterY(),
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                false
        );
    }

    /**
     * Create a bullet in cross pattern (shoots in 4 directions)
     */
    private Bullet createCrossBullet() {
        int direction = ((int)rotation / 10) % 4;
        double angle = Math.toRadians(direction * 90);
        double speed = 5.0;

        return new Bullet(
                getCenterX(),
                getCenterY(),
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                false
        );
    }

    /**
     * Create a bullet in ring pattern (shoots in 8 directions simultaneously)
     * Note: Only returns one bullet, but creates the illusion of multiple
     */
    private Bullet createRingBullet() {
        int segment = ((int)rotation / 5) % 8;
        double angle = Math.toRadians(segment * 45);
        double speed = 4.5;

        return new Bullet(
                getCenterX(),
                getCenterY(),
                Math.cos(angle) * speed,
                Math.sin(angle) * speed,
                false
        );
    }

    /**
     * Activate shield that reduces damage
     */
    private void activateShield() {
        shieldActive = true;
        shieldTimer = 120; // 2 seconds of shield
    }

    @Override
    public void takeDamage(int damage) {
        if (shieldActive) {
            damage = damage / 2; // Reduce damage when shield is active
        }
        super.takeDamage(damage);
    }

    // Getters
    public double getRotation() { return rotation; }
    public boolean isShieldActive() { return shieldActive; }
}