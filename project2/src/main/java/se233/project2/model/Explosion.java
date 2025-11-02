package se233.project2.model;

/**
 * Explosion animation effect
 */
public class Explosion {
    private double x;
    private double y;
    private int frame;
    private int maxFrames;
    private double size;
    private boolean finished;

    public Explosion(double x, double y) {
        this.x = x;
        this.y = y;
        this.frame = 0;
        this.maxFrames = 20; // Animation lasts 20 frames
        this.size = 40;
        this.finished = false;
    }

    /**
     * Update explosion animation
     */
    public void update() {
        frame++;

        // Grow then shrink
        if (frame < maxFrames / 2) {
            size += 3;
        } else {
            size -= 3;
        }

        if (frame >= maxFrames) {
            finished = true;
        }
    }

    /**
     * Get current animation progress (0.0 to 1.0)
     */
    public double getProgress() {
        return (double) frame / maxFrames;
    }

    // Getters
    public double getX() { return x; }
    public double getY() { return y; }
    public int getFrame() { return frame; }
    public double getSize() { return size; }
    public boolean isFinished() { return finished; }
}