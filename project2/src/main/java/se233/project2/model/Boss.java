package se233.project2.model;

import se233.project2.utils.Constants;

/**
 * Abstract base class for all bosses
 */
public abstract class Boss extends Character {
    protected int attackCooldown;
    protected int currentCooldown;
    protected int hitScore;
    protected int defeatScore;
    protected BossState state;
    protected int phase;

    public enum BossState {
        IDLE,
        ATTACKING,
        MOVING,
        HURT,
        DEFEATED
    }

    public Boss(double x, double y, double width, double height, int maxHealth, int hitScore, int defeatScore) {
        super(x, y, width, height, maxHealth);
        this.hitScore = hitScore;
        this.defeatScore = defeatScore;
        this.attackCooldown = 60;
        this.currentCooldown = 0;
        this.state = BossState.IDLE;
        this.phase = 1;
    }

    public abstract Bullet attack();
    protected abstract void updateBehavior();

    @Override
    public void update() {
        if (!alive) {
            state = BossState.DEFEATED;
            return;
        }

        // Update cooldown
        if (currentCooldown > 0) currentCooldown--;

        // Update phase and behavior
        updatePhase();
        updateBehavior();

        // Apply movement
        x += velocityX;
        y += velocityY;

        // --- 🔒 ล็อกไม่ให้บอสหลุดออกจากขอบจอ ---
        double minX = 0;
        double maxX = Constants.SCREEN_WIDTH - width;
        if (x < minX) x = minX;
        if (x > maxX) x = maxX;

        double minY = 0;
        double maxY = Constants.GROUND_Y - height;
        if (y < minY) y = minY;
        if (y > maxY) y = maxY;
    }

    protected void updatePhase() {
        double healthPercent = (double) health / maxHealth;
        if (healthPercent > 0.66) {
            phase = 1;
        } else if (healthPercent > 0.33) {
            phase = 2;
        } else {
            phase = 3;
        }
    }

    @Override
    public void takeDamage(int damage) {
        super.takeDamage(damage);
        if (alive) state = BossState.HURT;
    }

    protected boolean canAttack() {
        return currentCooldown <= 0;
    }

    protected void resetCooldown() {
        currentCooldown = attackCooldown;
    }

    public abstract String getBossName();

    public int getHitScore() { return hitScore; }
    public int getDefeatScore() { return defeatScore; }
    public BossState getState() { return state; }
    public void setState(BossState state) { this.state = state; }
    public int getPhase() { return phase; }
    public int getAttackCooldown() { return attackCooldown; }
    public void setAttackCooldown(int cooldown) { this.attackCooldown = cooldown; }
}
