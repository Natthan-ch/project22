package se233.project2.model;

/**
 * Weapon class for player shooting mechanics
 */
public class Weapon {
    private WeaponType weaponType;
    private static final double BULLET_SPEED = 10.0;

    public enum WeaponType {
        NORMAL,    // Single shot
        SPREAD,    // Three bullets spread
        LASER      // Fast continuous beam
    }

    public Weapon() {
        this.weaponType = WeaponType.NORMAL;
    }

    /**
     * Fire a bullet based on weapon type
     * @param x Starting X
     * @param y Starting Y
     * @param facingRight Direction
     * @param target Optional target (for auto-aim)
     */
    public Bullet fire(double x, double y, boolean facingRight, Boss target) {
        double direction = facingRight ? 1 : -1;

        switch (weaponType) {
            case NORMAL:
                return new Bullet(x, y, BULLET_SPEED * direction, 0, true);

            case SPREAD:
                if (target == null) {
                    // ยิงเหมือน NORMAL ถ้าไม่มีเป้า
                    return new Bullet(x, y, BULLET_SPEED * direction, 0, true);
                } else {
                    // ยิง Spread Shot เล็งบอส
                    double dx = target.getCenterX() - x;
                    double dy = target.getCenterY() - y;
                    double distance = Math.sqrt(dx * dx + dy * dy);
                    if (distance == 0) distance = 1;
                    dx /= distance;
                    dy /= distance;

                    // กระจาย 3 ลูก -10, 0, +10 องศา
                    double baseAngle = Math.atan2(dy, dx);
                    double spreadAngle = Math.toRadians(10);
                    int shotIndex = (int) (Math.random() * 3); // -1,0,1
                    double angle = baseAngle + (shotIndex - 1) * spreadAngle;

                    double vx = Math.cos(angle) * BULLET_SPEED;
                    double vy = Math.sin(angle) * BULLET_SPEED;

                    return new Bullet(x, y, vx, vy, true);
                }

            case LASER:
                Bullet laser = new Bullet(x, y, BULLET_SPEED * 1.5 * direction, 0, true);
                laser.setDamage(2);
                return laser;

            default:
                return new Bullet(x, y, BULLET_SPEED * direction, 0, true);
        }
    }

    // Getters and Setters
    public WeaponType getWeaponType() { return weaponType; }
    public void setWeaponType(WeaponType weaponType) { this.weaponType = weaponType; }
}
