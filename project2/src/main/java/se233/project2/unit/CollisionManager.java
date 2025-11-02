package se233.project2.unit;

import se233.project2.model.Bullet;
import se233.project2.model.Character;

/**
 * Manages collision detection between game entities
 */
public class CollisionManager {

    /**
     * Check collision between bullet and character using AABB
     * (Axis-Aligned Bounding Box)
     */
    public boolean checkCollision(Bullet bullet, Character character) {
        if (bullet == null || character == null) {
            return false;
        }

        return bullet.getX() < character.getX() + character.getWidth() &&
                bullet.getX() + bullet.getWidth() > character.getX() &&
                bullet.getY() < character.getY() + character.getHeight() &&
                bullet.getY() + bullet.getHeight() > character.getY();
    }

    /**
     * Check collision between two characters
     */
    public boolean checkCollision(Character char1, Character char2) {
        if (char1 == null || char2 == null) {
            return false;
        }

        return char1.getX() < char2.getX() + char2.getWidth() &&
                char1.getX() + char1.getWidth() > char2.getX() &&
                char1.getY() < char2.getY() + char2.getHeight() &&
                char1.getY() + char1.getHeight() > char2.getY();
    }

    /**
     * Check collision between two bullets
     */
    public boolean checkCollision(Bullet bullet1, Bullet bullet2) {
        if (bullet1 == null || bullet2 == null) {
            return false;
        }

        return bullet1.getX() < bullet2.getX() + bullet2.getWidth() &&
                bullet1.getX() + bullet1.getWidth() > bullet2.getX() &&
                bullet1.getY() < bullet2.getY() + bullet2.getHeight() &&
                bullet1.getY() + bullet1.getHeight() > bullet2.getY();
    }

    /**
     * Check circular collision (for more accurate collision on circular objects)
     */
    public boolean checkCircularCollision(double x1, double y1, double radius1,
                                          double x2, double y2, double radius2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double distance = Math.sqrt(dx * dx + dy * dy);

        return distance < (radius1 + radius2);
    }

    /**
     * Check if a point is inside a character's bounding box
     */
    public boolean checkPointInCharacter(double x, double y, Character character) {
        if (character == null) {
            return false;
        }

        return x >= character.getX() &&
                x <= character.getX() + character.getWidth() &&
                y >= character.getY() &&
                y <= character.getY() + character.getHeight();
    }

    /**
     * Get distance between two characters (center to center)
     */
    public double getDistance(Character char1, Character char2) {
        if (char1 == null || char2 == null) {
            return Double.MAX_VALUE;
        }

        double dx = char2.getCenterX() - char1.getCenterX();
        double dy = char2.getCenterY() - char1.getCenterY();

        return Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Check if character is within certain distance of another
     */
    public boolean isWithinRange(Character char1, Character char2, double range) {
        return getDistance(char1, char2) <= range;
    }

    /**
     * Get collision side (for knockback effects)
     * Returns: "top", "bottom", "left", "right"
     */
    public String getCollisionSide(Character moving, Character stationary) {
        if (moving == null || stationary == null) {
            return "none";
        }

        double movingCenterX = moving.getCenterX();
        double movingCenterY = moving.getCenterY();
        double stationaryCenterX = stationary.getCenterX();
        double stationaryCenterY = stationary.getCenterY();

        double dx = movingCenterX - stationaryCenterX;
        double dy = movingCenterY - stationaryCenterY;

        // Determine which side has the greatest overlap
        if (Math.abs(dx) > Math.abs(dy)) {
            return dx > 0 ? "right" : "left";
        } else {
            return dy > 0 ? "bottom" : "top";
        }
    }
}