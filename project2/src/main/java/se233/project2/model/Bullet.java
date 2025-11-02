package se233.project2.model;

import se233.project2.utils.Constants;

import java.awt.*;

/**
 * Bullet class for both player and enemy projectiles
 */
public class Bullet {
    private double x;
    private double y;
    private double velocityX;
    private double velocityY;
    private double width;
    private double height;
    private int damage;
    private boolean isPlayerBullet;
    private boolean active;
    private String sprite;

    public Bullet(double x, double y, double velocityX, double velocityY, boolean isPlayerBullet) {
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.isPlayerBullet = isPlayerBullet;
        this.active = true;
        this.damage = 1;

        if (isPlayerBullet) {
            this.width = 12;
            this.height = 6;
            this.sprite = "player_bullet.png";
        } else {
            this.width = 10;
            this.height = 10;
            this.sprite = "enemy_bullet.png";
        }
    }

    /**
     * Update bullet position
     */
    public void update() {
        x += velocityX;
        y += velocityY;
    }

    /**
     * Check if bullet is out of screen bounds
     */
    public boolean isOutOfBounds() {
        return x < -50 || x > Constants.SCREEN_WIDTH + 50 ||
                y < -50 || y > Constants.SCREEN_HEIGHT + 50;
    }

    /**
     * Check collision with a character
     */
    public boolean collidesWith(Character character) {
        return x < character.getX() + character.getWidth() &&
                x + width > character.getX() &&
                y < character.getY() + character.getHeight() &&
                y + height > character.getY();
    }

    /**
     * Deactivate bullet (hit something)
     */
    public void deactivate() {
        active = false;
    }

    // Getters and Setters
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getVelocityX() { return velocityX; }
    public void setVelocityX(double vx) { this.velocityX = vx; }

    public double getVelocityY() { return velocityY; }
    public void setVelocityY(double vy) { this.velocityY = vy; }

    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }

    public boolean isPlayerBullet() { return isPlayerBullet; }
    public boolean isActive() { return active; }

    public String getSprite() { return sprite; }
    public void setSprite(String sprite) { this.sprite = sprite; }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, (int) width, (int) height);
    }
}