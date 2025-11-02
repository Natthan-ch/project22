package se233.project2.model;

import se233.project2.utils.Constants;

/**
 * Represents a single boss fight stage
 */
public class GameStage {
    private int stageNumber;
    private String stageName;
    private Player player;
    private Boss currentBoss;
    private boolean initialized;
    private int stageWidth;
    private int stageHeight;

    public GameStage(int stageNumber, String stageName) {
        this.stageNumber = stageNumber;
        this.stageName = stageName;
        this.initialized = false;

        // ใช้ขนาด stage ที่เหมาะสม = 3 เท่าของหน้าจอ
        this.stageWidth = Constants.SCREEN_WIDTH * 3; // 2400px
        this.stageHeight = Constants.SCREEN_HEIGHT;
    }

    /**
     * Initialize the stage (create player and boss)
     */
    public void initialize() {
        // Player spawn ทางซ้าย
        player = new Player(100, Constants.GROUND_Y);

        // Boss spawn: ใกล้ๆ เพื่อทดสอบว่าเห็นบอสไหม
        int bossX = 600; // ห่างแค่ 500px เท่านั้น - เดินไปเห็นทันที!

        switch (stageNumber) {
            case 1:
                currentBoss = new Boss1();
                currentBoss.setX(bossX);
                currentBoss.setY(Constants.GROUND_Y - currentBoss.getHeight());
                break;
            case 2:
                currentBoss = new Boss2(player);
                currentBoss.setX(bossX);
                currentBoss.setY(Constants.GROUND_Y - currentBoss.getHeight());
                break;
            case 3:
                currentBoss = new Boss3();
                currentBoss.setX(bossX);
                currentBoss.setY(Constants.GROUND_Y - currentBoss.getHeight());
                break;
            default:
                currentBoss = new Boss1();
                currentBoss.setX(bossX);
                currentBoss.setY(Constants.GROUND_Y - currentBoss.getHeight());
        }

        initialized = true;

        // Debug log
        System.out.println("=== Stage " + stageNumber + " Initialized ===");
        System.out.println("Player X: " + player.getX() + ", Y: " + player.getY());
        System.out.println("Boss X: " + currentBoss.getX() + ", Y: " + currentBoss.getY());
        System.out.println("Boss Size: " + currentBoss.getWidth() + "x" + currentBoss.getHeight());
        System.out.println("Distance: " + (currentBoss.getX() - player.getX()) + "px");
        System.out.println("Stage Width: " + stageWidth);
        System.out.println("Ground Y: " + Constants.GROUND_Y);
    }

    /**
     * Check if stage is completed (boss defeated)
     */
    public boolean isCompleted() {
        return currentBoss != null && !currentBoss.isAlive();
    }

    // Getters
    public int getStageNumber() { return stageNumber; }
    public String getStageName() { return stageName; }
    public Player getPlayer() { return player; }
    public Boss getCurrentBoss() { return currentBoss; }
    public boolean isInitialized() { return initialized; }
    public int getStageWidth() { return stageWidth; }
    public int getStageHeight() { return stageHeight; }
}