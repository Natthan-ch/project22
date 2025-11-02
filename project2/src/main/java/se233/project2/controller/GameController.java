package se233.project2.controller;

import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.input.KeyCode;
import se233.project2.model.*;
import se233.project2.model.exception.*;
import se233.project2.unit.CollisionManager;
import se233.project2.unit.GameLogger;
import se233.project2.unit.SoundManager;
import se233.project2.view.GameView;
import se233.project2.view.StageTransitionView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Main game controller that handles game loop and game logic
 */
public class GameController {
    private Game game;
    private GameView gameView;
    private InputController inputController;
    private CollisionManager collisionManager;
    private GameLogger logger;
    private SoundManager soundManager;
    private StageTransitionView transitionView;

    private AnimationTimer gameLoop;
    private boolean isRunning;
    private long lastShootTime;
    private static final long SHOOT_COOLDOWN = 200_000_000; // 200ms in nanoseconds

    private List<Bullet> playerBullets;
    private List<Bullet> enemyBullets;
    private List<Explosion> explosions;

    public GameController(Game game, GameView gameView) {
        this.game = game;
        this.gameView = gameView;
        this.inputController = new InputController();
        this.collisionManager = new CollisionManager();
        this.logger = GameLogger.getInstance();
        this.soundManager = SoundManager.getInstance();
        this.transitionView = new StageTransitionView();

        this.playerBullets = new ArrayList<>();
        this.enemyBullets = new ArrayList<>();
        this.explosions = new ArrayList<>();
        this.isRunning = false;
        this.lastShootTime = 0;

        logger.logInfo("GameController initialized");
    }

    // --- START GAME LOOP ---
    public void startGame() {
        if (isRunning) {
            logger.logWarning("Attempted to start game while already running");
            return;
        }

        isRunning = true;
        game.startNewGame();
        gameView.updateLives(game.getLives());
        gameView.updateScore(game.getScore());

        logger.logInfo("Game started - Lives: " + game.getLives() + ", Stage: " + game.getCurrentStageNumber());

        initializeGameLoop();
        gameLoop.start();
    }

    private void initializeGameLoop() {
        // Attach input handlers
        gameView.getScene().setOnKeyPressed(inputController.getKeyPressedHandler());
        gameView.getScene().setOnKeyReleased(inputController.getKeyReleasedHandler());

        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                try {
                    update(now);
                    render();
                    inputController.clearFrameStates(); // ล้าง justPressed หลังแต่ละเฟรม
                } catch (GameException e) {
                    if (e instanceof OutOfLivesException) {
                        logger.logError("Game Over: " + e.getMessage());
                        gameOver(false);
                    } else {
                        logger.logError("Game exception: " + e.getMessage());
                        handleGameException(e);
                    }
                } catch (Exception e) {
                    logger.logError("Unexpected error in game loop: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        };
    }

    // --- UPDATE GAME STATE ---
    private void update(long now) throws GameException {
        if (!isRunning) return;

        GameStage currentStage = game.getCurrentStage();
        if (currentStage == null) {
            logger.logWarning("No current stage available");
            return;
        }

        Player player = currentStage.getPlayer();
        Boss currentBoss = currentStage.getCurrentBoss();

        updatePlayer(player, now);

        if (currentBoss != null && currentBoss.isAlive()) {
            updateBoss(currentBoss, now);
        } else if (currentBoss != null && !currentBoss.isAlive()) {
            handleBossDefeated(currentBoss);
        }

        updateBullets();
        updateExplosions();
        checkCollisions(player, currentBoss);
    }

    private void updatePlayer(Player player, long now) {
        if (!player.isAlive()) return;

        if (inputController.isPressed(KeyCode.LEFT) || inputController.isPressed(KeyCode.A)) {
            player.moveLeft();
            logger.logDebug("Player moving left to x=" + player.getX());
        }

        if (inputController.isPressed(KeyCode.RIGHT) || inputController.isPressed(KeyCode.D)) {
            player.moveRight();
            logger.logDebug("Player moving right to x=" + player.getX());
        }

        if ((inputController.isPressed(KeyCode.UP) || inputController.isPressed(KeyCode.W)
                || inputController.isPressed(KeyCode.SPACE)) && !player.isJumping() && !player.isProne()) {
            player.jump();
            logger.logInfo("Player jumped");
        }

        if ((inputController.isPressed(KeyCode.DOWN) || inputController.isPressed(KeyCode.S)) && !player.isJumping()) {
            player.setProne(true);
            logger.logDebug("Player prone");
        } else {
            player.setProne(false);
        }

        if (inputController.isPressed(KeyCode.Z) || inputController.isPressed(KeyCode.J)) {
            if (now - lastShootTime >= SHOOT_COOLDOWN) {
                shoot(player);
                lastShootTime = now;
            }
        }

        player.update();
    }

    private void shoot(Player player) {
        GameStage currentStage = game.getCurrentStage();
        Boss currentBoss = currentStage != null ? currentStage.getCurrentBoss() : null;

        // ส่ง currentBoss เข้าไปให้ Player เล็ง
        Bullet bullet = player.shoot(currentBoss);

        if (bullet != null) {
            playerBullets.add(bullet);
            soundManager.playShoot();
            logger.logInfo("Player shot bullet at (" + bullet.getX() + ", " + bullet.getY() + ")");
        }
    }

    private void updateBoss(Boss boss, long now) {
        boss.update();
        Bullet bossBullet = boss.attack();
        if (bossBullet != null) {
            enemyBullets.add(bossBullet);
            logger.logDebug("Boss fired bullet");
        }
    }

    private void updateBullets() {
        playerBullets.removeIf(bullet -> {
            bullet.update();
            boolean out = bullet.isOutOfBounds();
            if (out) logger.logDebug("Player bullet removed (out of bounds)");
            return out;
        });

        enemyBullets.removeIf(bullet -> {
            bullet.update();
            boolean out = bullet.isOutOfBounds();
            if (out) logger.logDebug("Enemy bullet removed (out of bounds)");
            return out;
        });
    }

    private void updateExplosions() {
        explosions.removeIf(explosion -> {
            explosion.update();
            return explosion.isFinished();
        });
    }

    private void checkCollisions(Player player, Boss boss) throws GameException {
        if (!player.isAlive()) return;

        // Player bullets hit boss
        if (boss != null && boss.isAlive()) {
            Iterator<Bullet> playerBulletIterator = playerBullets.iterator();
            while (playerBulletIterator.hasNext()) {
                Bullet bullet = playerBulletIterator.next();
                if (collisionManager.checkCollision(bullet, boss)) {
                    boss.takeDamage(bullet.getDamage());
                    game.addScore(boss.getHitScore());
                    gameView.updateScore(game.getScore());
                    createExplosion(bullet.getX(), bullet.getY());
                    soundManager.playExplosion();
                    playerBulletIterator.remove();
                    logger.logInfo("Boss hit! HP: " + boss.getHealth() + ", Score: " + game.getScore());
                }
            }
        }

        // Enemy bullets hit player
        Iterator<Bullet> enemyBulletIterator = enemyBullets.iterator();
        while (enemyBulletIterator.hasNext()) {
            Bullet bullet = enemyBulletIterator.next();
            if (collisionManager.checkCollision(bullet, player)) {
                handlePlayerHit(player);
                enemyBulletIterator.remove();
            }
        }

        // Boss collides with player
        if (boss != null && boss.isAlive() && collisionManager.checkCollision(player, boss)) {
            handlePlayerHit(player);
        }
    }

    private void handlePlayerHit(Player player) throws GameException, OutOfLivesException {
        player.setAlive(false);
        createExplosion(player.getX(), player.getY());
        soundManager.playDeath();

        logger.logInfo("Player hit! Lives remaining: " + (game.getLives() - 1));

        game.loseLife();
        gameView.updateLives(game.getLives());
        respawnPlayer();
    }


    private void respawnPlayer() {
        enemyBullets.clear();
        GameStage currentStage = game.getCurrentStage();
        if (currentStage != null) {
            Player player = currentStage.getPlayer();
            player.respawn();
            logger.logInfo("Player respawned");
        }
    }

    private void handleBossDefeated(Boss boss) {
        logger.logInfo("Boss defeated! Score: " + game.getScore());
        game.addScore(boss.getDefeatScore());
        gameView.updateScore(game.getScore());
        createExplosion(boss.getX(), boss.getY());
        soundManager.playExplosion();
        enemyBullets.clear();

        if (game.hasNextStage()) {
            // หยุดเกมชั่วคราว
            pauseGame();

            // ไปด่านถัดไป
            game.nextStage();
            gameView.setStageBackground(game.getCurrentStageNumber());

            // เพิ่ม transition view ลงใน gameView
            if (!gameView.getChildren().contains(transitionView)) {
                gameView.getChildren().add(transitionView);
            }

            // แสดง transition และเริ่มเกมใหม่เมื่อจบ
            // ส่ง stageNumber และ totalStages (3 ด่าน)
            transitionView.show(game.getCurrentStageNumber(), 3, () -> {
                resumeGame();
                logger.logInfo("Started stage " + game.getCurrentStageNumber());
            });

            logger.logInfo("Moving to stage " + game.getCurrentStageNumber());
        } else {
            gameOver(true);
        }
    }

    private void createExplosion(double x, double y) {
        explosions.add(new Explosion(x, y));
    }

    private void render() {
        GameStage currentStage = game.getCurrentStage();
        if (currentStage == null) return;

        gameView.render(
                currentStage.getPlayer(),
                currentStage.getCurrentBoss(),
                playerBullets,
                enemyBullets,
                explosions
        );
    }

    /**
     * จบเกม - แสดงหน้า Game Over และเชื่อมต่อปุ่ม
     */
    private void gameOver(boolean won) {
        isRunning = false;
        if (gameLoop != null) gameLoop.stop();
        logger.logInfo("Game ended - Won: " + won + ", Final Score: " + game.getScore());

        // แสดง GameOverView
        gameView.showGameOver(won, game.getScore());

        // เชื่อมต่อปุ่ม Restart
        gameView.getGameOverView().getRestartButton().setOnAction(e -> {
            logger.logInfo("Restart button clicked");
            gameView.hideGameOver(); // ซ่อน GameOverView
            cleanupGame(); // ล้างข้อมูลเกมเก่า
            startGame(); // เริ่มเกมใหม่
        });

        // เชื่อมต่อปุ่ม Exit - ปิดโปรแกรม
        gameView.getGameOverView().getMenuButton().setOnAction(e -> {
            logger.logInfo("Exit button clicked - Closing application");
            gameView.hideGameOver(); // ซ่อน GameOverView
            cleanupGame(); // ล้างข้อมูล
            Platform.exit(); // ปิดโปรแกรม JavaFX
            System.exit(0); // ปิดโปรแกรมสมบูรณ์
        });
    }

    /**
     * ล้างข้อมูลเกม
     */
    private void cleanupGame() {
        playerBullets.clear();
        enemyBullets.clear();
        explosions.clear();
        lastShootTime = 0;
        logger.logInfo("Game data cleaned up");
    }

    private void handleGameException(GameException e) {
        logger.logError("Game exception handled: " + e.getMessage());
    }

    public void pauseGame() {
        if (isRunning && gameLoop != null) {
            gameLoop.stop();
            isRunning = false;
            logger.logInfo("Game paused");
        }
    }

    public void resumeGame() {
        if (!isRunning && gameLoop != null) {
            gameLoop.start();
            isRunning = true;
            logger.logInfo("Game resumed");
        }
    }

    public void stopGame() {
        if (gameLoop != null) gameLoop.stop();
        isRunning = false;
        logger.logInfo("Game stopped");
    }

    public InputController getInputController() {
        return inputController;
    }

    public boolean isRunning() {
        return isRunning;
    }
}