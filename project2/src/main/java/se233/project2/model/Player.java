package se233.project2.model;

import se233.project2.utils.Constants;

/**
 * Player character class
 */
public class Player extends Character {
    private static final double MOVE_SPEED = 5.0;
    private static final double JUMP_FORCE = -15.0;
    private static final double GRAVITY = 0.8;
    private static final double GROUND_Y = Constants.GROUND_Y;

    private boolean jumping;
    private boolean prone;
    private boolean facingRight;
    private Weapon weapon;
    private double spawnX;
    private double spawnY;

    public Player(double x, double y) {
        super(x, y, 40, 50, 1); // Player dies in one hit
        this.spawnX = x;
        this.spawnY = y;
        this.jumping = false;
        this.prone = false;
        this.facingRight = true;
        this.weapon = new Weapon();
        this.spriteSheet = "player_sprite.png";
    }

    @Override
    public void update() {
        // Apply gravity
        velocityY += GRAVITY;
        y += velocityY;

        // Check if player has landed on the ground
        if (y >= GROUND_Y) {
            y = GROUND_Y;
            velocityY = 0;
            jumping = false;
        } else {
            jumping = true;
        }

        // Clamp horizontal position to screen bounds
        if (x < 0) x = 0;
        if (x > Constants.SCREEN_WIDTH - width) x = Constants.SCREEN_WIDTH - width;

        // Update height based on prone state
        height = prone ? 25 : 50;
    }

    /**
     * Move player left
     */
    public void moveLeft() {
        x -= MOVE_SPEED;
        facingRight = false;
    }

    /**
     * Move player right
     */
    public void moveRight() {
        x += MOVE_SPEED;
        facingRight = true;
    }

    /**
     * Make player jump
     */
    public void jump() {
        if (!jumping && !prone) {
            velocityY = JUMP_FORCE;
            jumping = true;
        }
    }

    /**
     * Shoot a bullet
     */
    public Bullet shoot(Boss targetBoss) {
        double bulletX = x + width / 2;
        double bulletY = prone ? y + height / 2 : y + height / 3;

        if (targetBoss != null) {
            // ยิงเล็งบอส
            double dx = targetBoss.getCenterX() - bulletX;
            double dy = targetBoss.getCenterY() - bulletY;
            double distance = Math.sqrt(dx * dx + dy * dy);
            if (distance > 0) {
                dx /= distance;
                dy /= distance;
            }
            double speed = 10.0; // ความเร็วกระสุนแรงขึ้น
            Bullet bullet = new Bullet(bulletX, bulletY, dx * speed, dy * speed, true);
            bullet.setDamage(3); // ทำให้แรงขึ้น
            return bullet;
        } else {
            // ยิงตรงปกติ
            double speed = 10.0;
            double vx = facingRight ? speed : -speed;
            Bullet bullet = new Bullet(bulletX, bulletY, vx, 0, true);
            bullet.setDamage(3);
            return bullet;
        }
    }


    /**
     * Respawn player at spawn point
     */
    public void respawn() {
        x = spawnX;
        y = spawnY;
        velocityX = 0;
        velocityY = 0;
        alive = true;
        health = maxHealth;
        jumping = false;
        prone = false;
    }

    /**
     * Upgrade weapon to spread shot
     */
    public void upgradeToSpreadShot() {
        weapon.setWeaponType(Weapon.WeaponType.SPREAD);
    }

    /**
     * Upgrade weapon to laser
     */
    public void upgradeToLaser() {
        weapon.setWeaponType(Weapon.WeaponType.LASER);
    }

    /**
     * Reset weapon to normal
     */
    public void resetWeapon() {
        weapon.setWeaponType(Weapon.WeaponType.NORMAL);
    }

    // Getters and Setters
    public boolean isJumping() { return jumping; }
    public void setJumping(boolean jumping) { this.jumping = jumping; }

    public boolean isProne() { return prone; }
    public void setProne(boolean prone) { this.prone = prone; }

    public boolean isFacingRight() { return facingRight; }
    public void setFacingRight(boolean facingRight) { this.facingRight = facingRight; }

    public Weapon getWeapon() { return weapon; }
}