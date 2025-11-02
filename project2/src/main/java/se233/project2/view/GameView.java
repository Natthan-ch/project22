package se233.project2.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import se233.project2.model.*;
import se233.project2.utils.Constants;

import java.util.List;

/**
 * Main game view that renders the game with images and camera system
 */
public class GameView extends Pane {
    private Canvas canvas;
    private GraphicsContext gc;
    private ScoreOverlay scoreOverlay;
    private GameOverView gameOverView;

    // =================== Camera System ===================
    private double cameraX = 0;
    private double stageWidth = Constants.SCREEN_WIDTH * 3; // 3 หน้าจอ (2400px)
    private final double CAMERA_SMOOTH = 0.15;
    // ====================================================

    // =================== File Paths ===================
    private final String BACKGROUND_STAGE1 = "/image/NES - Contra - Enemies & Bosses - Defense Wall.png";
    private final String BACKGROUND_STAGE2 = "/image/NES - Contra - Stages - Stage 8.jpg";
    private final String BACKGROUND_STAGE3 = "/image/background3.png";

    private final String PLAYER_SPRITE_PATH = "/image/cat.png";
    private final String BOSS1_IMAGE_PATH = "/image/NES - Contra - Enemies & Bosses - Defense Wall.png";
    private final String BOSS2_IMAGE_PATH = "/image/boss2.png";
    private final String BOSS3_IMAGE_PATH = "/image/boss3.png";
    // ==================================================

    // Images
    private Image backgroundImage;
    private Image playerSpriteSheet;
    private Image boss1Image;
    private Image boss2Image;
    private Image boss3Image;

    // Animation
    private int currentFrame = 0;
    private int frameCounter = 0;
    private final int FRAME_DELAY = 8;
    private final int TOTAL_FRAMES = 4;
    private double frameWidth = 0;
    private double frameHeight = 0;

    // Debug mode
    private boolean showDebug = false;

    public GameView() {
        canvas = new Canvas(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        gc = canvas.getGraphicsContext2D();

        scoreOverlay = new ScoreOverlay();

        getChildren().addAll(canvas, scoreOverlay);

        setPrefSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        setMaxSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        setMinSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        loadImages();
    }

    /** โหลดภาพทั้งหมด */
    private void loadImages() {
        try {
            // โหลด background แบบปรับขนาดให้พอดีกับ stage width
            backgroundImage = new Image(
                    getClass().getResourceAsStream(BACKGROUND_STAGE1),
                    stageWidth,  // ปรับความกว้างตาม stage
                    Constants.SCREEN_HEIGHT,
                    false, // preserveRatio = false
                    true   // smooth = true
            );

            playerSpriteSheet = new Image(getClass().getResourceAsStream(PLAYER_SPRITE_PATH));
            frameWidth = playerSpriteSheet.getWidth() / TOTAL_FRAMES;
            frameHeight = playerSpriteSheet.getHeight();

            boss1Image = new Image(getClass().getResourceAsStream(BOSS1_IMAGE_PATH));
            boss2Image = new Image(getClass().getResourceAsStream(BOSS2_IMAGE_PATH));
            boss3Image = new Image(getClass().getResourceAsStream(BOSS3_IMAGE_PATH));

        } catch (Exception e) {
            System.err.println("Error loading images: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** เปลี่ยน background ตาม stage */
    public void setStageBackground(int stage) {
        try {
            switch (stage) {
                case 1:
                    backgroundImage = new Image(
                            getClass().getResourceAsStream(BACKGROUND_STAGE1),
                            stageWidth,
                            Constants.SCREEN_HEIGHT,
                            false,
                            true
                    );
                    break;
                case 2:
                    backgroundImage = new Image(
                            getClass().getResourceAsStream(BACKGROUND_STAGE2),
                            stageWidth,
                            Constants.SCREEN_HEIGHT,
                            false,
                            true
                    );
                    break;
                case 3:
                    backgroundImage = new Image(
                            getClass().getResourceAsStream(BACKGROUND_STAGE3),
                            stageWidth,
                            Constants.SCREEN_HEIGHT,
                            false,
                            true
                    );
                    break;
                default:
                    backgroundImage = new Image(
                            getClass().getResourceAsStream(BACKGROUND_STAGE1),
                            stageWidth,
                            Constants.SCREEN_HEIGHT,
                            false,
                            true
                    );
            }
        } catch (Exception e) {
            System.err.println("Error loading background for stage " + stage + ": " + e.getMessage());
        }
    }

    public void setStageWidth(int width) {
        this.stageWidth = width;
        this.cameraX = 0;
    }

    /**
     * Render the entire game scene with camera system
     */
    public void render(Player player, Boss boss,
                       List<Bullet> playerBullets,
                       List<Bullet> enemyBullets,
                       List<Explosion> explosions) {

        if (player != null && player.isAlive()) {
            updateCamera(player);
        }

        clearCanvas();

        // วาดโลกเกม (เลื่อนตามกล้อง)
        gc.save();
        gc.translate(-cameraX, 0);

        drawBackground();
        drawGround();

        // วาด platforms จากแมป
        drawPlatforms();

        if (player != null && player.isAlive()) {
            if (playerSpriteSheet != null) {
                drawPlayerAnimated(player);
            } else {
                drawPlayer(player);
            }
        }

        if (boss != null && boss.isAlive()) {
            drawBoss(boss);
        }

        drawBullets(playerBullets, enemyBullets);
        drawExplosions(explosions);

        // Debug info
        if (showDebug) {
            drawDebugInfo(player, boss);
        }

        gc.restore();

        // UI (ไม่เลื่อนตามกล้อง)
        if (boss != null && boss.isAlive()) {
            drawBossHealthBar(boss);
        }
    }

    /**
     * อัพเดทกล้องให้ตามผู้เล่น
     */
    private void updateCamera(Player player) {
        double targetX = player.getX() + player.getWidth() / 2 - Constants.SCREEN_WIDTH / 2;

        if (targetX < 0) {
            targetX = 0;
        }

        double maxCameraX = stageWidth - Constants.SCREEN_WIDTH;
        if (targetX > maxCameraX) {
            targetX = maxCameraX;
        }

        cameraX += (targetX - cameraX) * CAMERA_SMOOTH;
    }

    private void clearCanvas() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
    }

    /**
     * วาด platforms จากแมป Contra
     * คำนวณตำแหน่งจากแมปจริง (scaled)
     */
    private void drawPlatforms() {
        gc.setFill(Color.rgb(100, 80, 60, 0.0)); // โปร่งใสเพราะมีภาพพื้นหลังแล้ว
        gc.setStroke(Color.ORANGE);
        gc.setLineWidth(2);

        // คำนวณตำแหน่ง platform ตาม scale ของแมป
        double scale = stageWidth / 6400.0; // อัตราส่วนการ scale

        // Platform ตามแมป Contra (คำนวณจากภาพจริง)
        // บันไดซ้าย
        drawPlatform(300 * scale, Constants.GROUND_Y - 80, 100, 15);
        drawPlatform(250 * scale, Constants.GROUND_Y - 130, 100, 15);

        // พื้นกลาง
        drawPlatform(600 * scale, Constants.GROUND_Y - 100, 150, 15);

        // บันไดขวา
        drawPlatform(1000 * scale, Constants.GROUND_Y - 80, 100, 15);
        drawPlatform(1100 * scale, Constants.GROUND_Y - 130, 100, 15);

        // พื้นสูงด้านขวา
        drawPlatform(1400 * scale, Constants.GROUND_Y - 150, 200, 15);
    }

    private void drawPlatform(double x, double y, double width, double height) {
        gc.fillRect(x, y, width, height);
        if (showDebug) {
            gc.strokeRect(x, y, width, height);
        }
    }

    private void drawBackground() {
        if (backgroundImage != null) {
            gc.drawImage(backgroundImage, 0, 0, stageWidth, Constants.SCREEN_HEIGHT);
        } else {
            gc.setFill(Color.rgb(20, 20, 40));
            gc.fillRect(0, 0, stageWidth, Constants.SCREEN_HEIGHT * 0.7);

            gc.setFill(Color.WHITE);
            for (int i = 0; i < 200; i++) {
                double x = (i * 137) % stageWidth;
                double y = (i * 73) % (Constants.SCREEN_HEIGHT * 0.7);
                gc.fillOval(x, y, 2, 2);
            }
        }
    }

    private void drawGround() {
        // ไม่ต้องวาดพื้นทึบเพราะมีภาพพื้นหลังแล้ว
        // วาดแค่เส้นเพื่อ debug
        if (showDebug) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(2);
            gc.strokeLine(0, Constants.GROUND_Y, stageWidth, Constants.GROUND_Y);
        }
    }

    private void drawPlayerAnimated(Player player) {
        double displayWidth = player.getWidth() * 0.7;
        double displayHeight = player.getHeight() * 0.7;

        double sourceX = currentFrame * frameWidth;
        double sourceY = 0;

        gc.save();

        if (!player.isFacingRight()) {
            gc.translate(player.getX() + displayWidth, player.getY());
            gc.scale(-1, 1);
            gc.drawImage(playerSpriteSheet,
                    sourceX, sourceY, frameWidth, frameHeight,
                    0, 0, displayWidth, displayHeight);
        } else {
            gc.drawImage(playerSpriteSheet,
                    sourceX, sourceY, frameWidth, frameHeight,
                    player.getX(), player.getY(), displayWidth, displayHeight);
        }

        gc.restore();

        // Debug hitbox
        if (showDebug) {
            gc.setStroke(Color.CYAN);
            gc.setLineWidth(2);
            gc.strokeRect(player.getX(), player.getY(), player.getWidth(), player.getHeight());
        }
    }

    public void updateAnimation(boolean isMoving) {
        if (isMoving) {
            frameCounter++;
            if (frameCounter >= FRAME_DELAY) {
                frameCounter = 0;
                currentFrame = (currentFrame + 1) % TOTAL_FRAMES;
            }
        } else {
            currentFrame = 0;
            frameCounter = 0;
        }
    }

    private void drawPlayer(Player player) {
        double x = player.getX();
        double y = player.getY();
        double w = player.getWidth();
        double h = player.getHeight();

        gc.setFill(Color.LIGHTBLUE);
        gc.fillRect(x, y, w, h);

        gc.setFill(Color.LIGHTCORAL);
        gc.fillOval(x + w / 4, y - 10, w / 2, 15);

        gc.setFill(Color.YELLOW);
        if (player.isFacingRight()) {
            gc.fillRect(x + w, y + h / 3, 10, 4);
        } else {
            gc.fillRect(x - 10, y + h / 3, 10, 4);
        }

        if (player.isProne()) {
            gc.setStroke(Color.RED);
            gc.setLineWidth(2);
            gc.strokeRect(x, y, w, h);
        }
    }

    private void drawBoss(Boss boss) {
        double x = boss.getX();
        double y = boss.getY();
        double w = boss.getWidth();
        double h = boss.getHeight();

        // Debug: บังคับแสดงตำแหน่งบอส
        System.out.println("Drawing Boss at X=" + x + ", Y=" + y +
                " | Camera=" + cameraX +
                " | Screen pos=" + (x - cameraX) +
                " | Size=" + w + "x" + h);

        Image bossImg = null;
        if (boss instanceof Boss1 && boss1Image != null) {
            bossImg = boss1Image;
        } else if (boss instanceof Boss2 && boss2Image != null) {
            bossImg = boss2Image;
        } else if (boss instanceof Boss3 && boss3Image != null) {
            bossImg = boss3Image;
        }

        // วาด fallback เสมอเพื่อดูว่าบอสอยู่ที่ไหน
        if (bossImg != null) {
            gc.drawImage(bossImg, x, y, w, h);
        }

        // วาด fallback ทับเพื่อให้เห็นชัดเจน
        {
            Color bossColor;
            if (boss instanceof Boss1) {
                bossColor = Color.DARKRED;
            } else if (boss instanceof Boss2) {
                bossColor = Color.DARKVIOLET;
            } else if (boss instanceof Boss3) {
                bossColor = Color.DARKGREEN;
                if (((Boss3) boss).isShieldActive()) {
                    gc.setStroke(Color.CYAN);
                    gc.setLineWidth(3);
                    double rotation = ((Boss3) boss).getRotation();
                    for (int i = 0; i < 8; i++) {
                        double angle = Math.toRadians(rotation + i * 45);
                        double sx = x + w / 2 + Math.cos(angle) * (w / 2 + 10);
                        double sy = y + h / 2 + Math.sin(angle) * (h / 2 + 10);
                        gc.strokeOval(sx - 5, sy - 5, 10, 10);
                    }
                }
            } else {
                bossColor = Color.DARKGRAY;
            }

            gc.setFill(bossColor);
            gc.fillRect(x, y, w, h);

            gc.setStroke(Color.RED);
            gc.setLineWidth(3);
            gc.strokeRect(x, y, w, h);

            gc.setFill(Color.YELLOW);
            gc.fillOval(x + w * 0.3, y + h * 0.3, 10, 10);
            gc.fillOval(x + w * 0.6, y + h * 0.3, 10, 10);
        }

        // Debug hitbox
        if (showDebug) {
            gc.setStroke(Color.LIME);
            gc.setLineWidth(3);
            gc.strokeRect(x, y, w, h);
        }
    }

    private void drawBullets(List<Bullet> playerBullets, List<Bullet> enemyBullets) {
        gc.setFill(Color.YELLOW);
        for (Bullet bullet : playerBullets) {
            gc.fillOval(bullet.getX(), bullet.getY(),
                    bullet.getWidth(), bullet.getHeight());
        }

        gc.setFill(Color.RED);
        for (Bullet bullet : enemyBullets) {
            gc.fillOval(bullet.getX(), bullet.getY(),
                    bullet.getWidth(), bullet.getHeight());
        }
    }

    private void drawExplosions(List<Explosion> explosions) {
        for (Explosion explosion : explosions) {
            double progress = explosion.getProgress();
            double alpha = 1.0 - progress;

            gc.setFill(Color.rgb(255, 200, 0, alpha * 0.7));
            gc.fillOval(explosion.getX() - explosion.getSize() / 2,
                    explosion.getY() - explosion.getSize() / 2,
                    explosion.getSize(), explosion.getSize());

            gc.setFill(Color.rgb(255, 100, 0, alpha));
            gc.fillOval(explosion.getX() - explosion.getSize() / 4,
                    explosion.getY() - explosion.getSize() / 4,
                    explosion.getSize() / 2, explosion.getSize() / 2);
        }
    }

    /**
     * วาดข้อมูล debug
     */
    private void drawDebugInfo(Player player, Boss boss) {
        gc.setFill(Color.YELLOW);
        gc.setFont(Font.font("Monospace", FontWeight.BOLD, 14));

        if (player != null) {
            String playerInfo = String.format("Player: X=%.0f Y=%.0f", player.getX(), player.getY());
            gc.fillText(playerInfo, 10, 20);
        }

        if (boss != null) {
            String bossInfo = String.format("Boss: X=%.0f Y=%.0f HP=%d",
                    boss.getX(), boss.getY(), boss.getHealth());
            gc.fillText(bossInfo, 10, 40);

            if (player != null) {
                double distanceX = boss.getX() - player.getX();
                String distInfo = String.format("Distance: %.0f px", Math.abs(distanceX));
                gc.fillText(distInfo, 10, 60);
            }
        }

        String camInfo = String.format("Camera: %.0f / %.0f", cameraX, stageWidth);
        gc.fillText(camInfo, 10, 80);
    }

    private void drawBossHealthBar(Boss boss) {
        double barWidth = 300;
        double barHeight = 20;
        double x = Constants.SCREEN_WIDTH / 2 - barWidth / 2;
        double y = 30;

        gc.setFill(Color.DARKGRAY);
        gc.fillRect(x, y, barWidth, barHeight);

        double healthPercent = (double) boss.getHealth() / boss.getMaxHealth();
        Color healthColor = healthPercent > 0.5 ? Color.GREEN :
                healthPercent > 0.25 ? Color.YELLOW : Color.RED;
        gc.setFill(healthColor);
        gc.fillRect(x, y, barWidth * healthPercent, barHeight);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRect(x, y, barWidth, barHeight);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        String bossText = boss.getBossName() + " - Phase " + boss.getPhase();
        gc.fillText(bossText, x, y - 5);
    }

    public void updateLives(int lives) {
        scoreOverlay.updateLives(lives);
    }

    public void updateScore(int score) {
        scoreOverlay.updateScore(score);
    }

    public void showStageTransition(int stageNumber) {
        gc.setFill(Color.rgb(0, 0, 0, 0.7));
        gc.fillRect(0, 0, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        String text = "STAGE " + stageNumber;
        gc.fillText(text, Constants.SCREEN_WIDTH / 2 - 100, Constants.SCREEN_HEIGHT / 2);
    }

    public void showGameOver(boolean won, int finalScore) {
        gameOverView = new GameOverView(won, finalScore, scoreOverlay.getHighScore());
        getChildren().add(gameOverView);
        gameOverView.toFront();
    }

    public void hideGameOver() {
        if (gameOverView != null) {
            getChildren().remove(gameOverView);
            gameOverView = null;
        }
    }

    public void resetCamera() {
        cameraX = 0;
    }

    public void toggleDebug() {
        showDebug = !showDebug;
        System.out.println("Debug mode: " + (showDebug ? "ON" : "OFF"));
    }

    public GameOverView getGameOverView() {
        return gameOverView;
    }

    public Canvas getCanvas() {
        return canvas;
    }

    public double getCameraX() {
        return cameraX;
    }
}