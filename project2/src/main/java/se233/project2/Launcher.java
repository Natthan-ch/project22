package se233.project2;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import se233.project2.controller.GameController;
import se233.project2.model.Game;
import se233.project2.unit.GameLogger;
import se233.project2.unit.SoundManager;
import se233.project2.utils.Constants;
import se233.project2.utils.ResourceLoader;
import se233.project2.view.GameOverView;
import se233.project2.view.GameView;
import se233.project2.view.MenuView;

/**
 * Main launcher class for Contra Boss Fights
 */
public class Launcher extends Application {
    private Stage primaryStage;
    private StackPane root;
    private Scene scene;

    private MenuView menuView;
    private GameView gameView;
    private GameOverView gameOverView;

    private Game game;
    private GameController gameController;

    private GameLogger logger;
    private SoundManager soundManager;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.logger = GameLogger.getInstance();
        this.soundManager = SoundManager.getInstance();

        logger.logInfo("=== CONTRA BOSS FIGHTS STARTING ===");

        // Initialize
        initializeGame();
        setupStage();
        showMainMenu();

        // Preload resources (optional, can be done in background)
        ResourceLoader.preloadImages();

        logger.logInfo("Application initialized successfully");
    }

    /**
     * Initialize game objects
     */
    private void initializeGame() {
        root = new StackPane();
        scene = new Scene(root, Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        // Create game model
        game = new Game();

        // Create views
        menuView = new MenuView();
        gameView = new GameView();

        // Setup menu buttons
        menuView.getStartButton().setOnAction(e -> startGame());
        menuView.getExitButton().setOnAction(e -> exitGame());

        logger.logInfo("Game objects initialized");
    }

    /**
     * Setup the primary stage
     */
    private void setupStage() {
        primaryStage.setTitle("Contra Boss Fights");
        primaryStage.setScene(scene);
        primaryStage.setResizable(false);
        primaryStage.setOnCloseRequest(e -> {
            e.consume();
            exitGame();
        });
        primaryStage.show();

        logger.logInfo("Stage setup complete");
    }

    /**
     * Show main menu
     */
    private void showMainMenu() {
        root.getChildren().clear();
        root.getChildren().add(menuView);

        // Stop game if running
        if (gameController != null && gameController.isRunning()) {
            gameController.stopGame();
        }

        logger.logInfo("Main menu displayed");
    }

    /**
     * Start the game
     */
    private void startGame() {
        logger.logInfo("Starting new game...");

        // Clear root and show game view
        root.getChildren().clear();
        root.getChildren().add(gameView);

        // Create new game and controller
        game = new Game();
        gameController = new GameController(game, gameView);

        // Setup input handling
        scene.setOnKeyPressed(gameController.getInputController().getKeyPressedHandler());
        scene.setOnKeyReleased(gameController.getInputController().getKeyReleasedHandler());

        // Request focus for input
        gameView.requestFocus();

        // Start game loop
        gameController.startGame();

        logger.logInfo("Game started successfully");
    }

    /**
     * Show game over screen
     */
    private void showGameOver(boolean won, int finalScore) {
        logger.logInfo("Game over - Won: " + won + ", Score: " + finalScore);

        // Stop game controller
        if (gameController != null) {
            gameController.stopGame();
        }

        // Submit high score
        int highScore = game.getScoreManager().getHighScore();
        game.getScoreManager().submitHighScore();

        // Create game over view
        gameOverView = new GameOverView(won, finalScore, highScore);

        // Setup buttons
        gameOverView.getRestartButton().setOnAction(e -> startGame());
        gameOverView.getMenuButton().setOnAction(e -> showMainMenu());

        // Show game over view
        root.getChildren().clear();
        root.getChildren().add(gameOverView);
    }

    /**
     * Exit the game
     */
    private void exitGame() {
        logger.logInfo("Exiting game...");

        // Stop game if running
        if (gameController != null) {
            gameController.stopGame();
        }

        // Cleanup resources
        soundManager.cleanup();
        ResourceLoader.clearCache();
        logger.close();

        // Close application
        primaryStage.close();
        System.exit(0);
    }

    /**
     * Main method
     */
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void stop() {
        logger.logInfo("Application stopping...");

        // Cleanup
        if (gameController != null) {
            gameController.stopGame();
        }
        soundManager.cleanup();
        logger.close();
    }
}