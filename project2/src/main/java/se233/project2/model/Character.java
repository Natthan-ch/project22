package se233.project2.model;

import java.awt.*;

/**
 * Abstract base class for all game characters (Player, Bosses)
 */
public abstract class Character {
    protected double x;
    protected double y;
    protected double width;
    protected double height;
    protected double velocityX;
    protected double velocityY;
    protected int health;
    protected int maxHealth;
    protected boolean alive;
    protected String spriteSheet;

    public Character(double x, double y, double width, double height, int maxHealth) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
        this.alive = true;
        this.velocityX = 0;
        this.velocityY = 0;
    }

    /**
     * Update character state (physics, animations, etc.)
     */
    public abstract void update();

    /**
     * Take damage
     */
    public void takeDamage(int damage) {
        health -= damage;
        if (health <= 0) {
            health = 0;
            alive = false;
        }
    }

    /**
     * Heal the character
     */
    public void heal(int amount) {
        health += amount;
        if (health > maxHealth) {
            health = maxHealth;
        }
    }

    /**
     * Check if character collides with another
     */
    public boolean collidesWith(Character other) {
        return x < other.x + other.width &&
                x + width > other.x &&
                y < other.y + other.height &&
                y + height > other.y;
    }

    /**
     * Check if point is inside character bounds
     */
    public boolean contains(double px, double py) {
        return px >= x && px <= x + width &&
                py >= y && py <= y + height;
    }

    // Getters and Setters
    public double getX() { return x; }
    public void setX(double x) { this.x = x; }

    public double getY() { return y; }
    public void setY(double y) { this.y = y; }

    public double getWidth() { return width; }
    public double getHeight() { return height; }

    public double getVelocityX() { return velocityX; }
    public void setVelocityX(double velocityX) { this.velocityX = velocityX; }

    public double getVelocityY() { return velocityY; }
    public void setVelocityY(double velocityY) { this.velocityY = velocityY; }

    public int getHealth() { return health; }
    public void setHealth(int health) {
        this.health = health;
        if (this.health <= 0) {
            this.health = 0;
            this.alive = false;
        }
    }

    public int getMaxHealth() { return maxHealth; }

    public boolean isAlive() { return alive; }
    public void setAlive(boolean alive) { this.alive = alive; }

    public String getSpriteSheet() { return spriteSheet; }
    public void setSpriteSheet(String spriteSheet) { this.spriteSheet = spriteSheet; }

    /**
     * Get center X coordinate
     */
    public double getCenterX() {
        return x + width / 2;
    }

    /**
     * Get center Y coordinate
     */
    public double getCenterY() {
        return y + height / 2;
    }

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, (int) width, (int) height);
    }
}