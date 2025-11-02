package se233.project2.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import se233.project2.utils.Constants;

/**
 * Game over screen view
 */
public class GameOverView extends VBox {
    private Text titleText;
    private Text scoreText;
    private Text highScoreText;
    private Button restartButton;
    private Button menuButton;
    private boolean isVictory;

    public GameOverView(boolean won, int finalScore, int highScore) {
        this.isVictory = won;

        // Title
        String titleString = won ? "VICTORY!" : "GAME OVER";
        Color titleColor = won ? Color.GREEN : Color.RED;

        titleText = new Text(titleString);
        titleText.setFont(Font.font("Arial", FontWeight.BOLD, 64));
        titleText.setFill(titleColor);
        titleText.setStroke(Color.WHITE);
        titleText.setStrokeWidth(2);

        // Score
        scoreText = new Text("Final Score: " + finalScore);
        scoreText.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        scoreText.setFill(Color.WHITE);

        // High score
        highScoreText = new Text("High Score: " + highScore);
        highScoreText.setFont(Font.font("Arial", FontWeight.NORMAL, 24));
        highScoreText.setFill(Color.YELLOW);

        // New high score indicator
        Text newHighScoreText = null;
        if (finalScore >= highScore) {
            newHighScoreText = new Text("★ NEW HIGH SCORE! ★");
            newHighScoreText.setFont(Font.font("Arial", FontWeight.BOLD, 28));
            newHighScoreText.setFill(Color.GOLD);
        }

        // Restart button
        restartButton = new Button("PLAY AGAIN");
        restartButton.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        restartButton.setPrefWidth(200);
        restartButton.setPrefHeight(50);
        restartButton.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );

        restartButton.setOnMouseEntered(e ->
                restartButton.setStyle(
                        "-fx-background-color: #45a049;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );
        restartButton.setOnMouseExited(e ->
                restartButton.setStyle(
                        "-fx-background-color: #4CAF50;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );

        // Exit button (เปลี่ยนจาก Main Menu เป็น Exit)
        menuButton = new Button("EXIT");
        menuButton.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        menuButton.setPrefWidth(180);
        menuButton.setPrefHeight(45);
        menuButton.setStyle(
                "-fx-background-color: #f44336;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );

        menuButton.setOnMouseEntered(e ->
                menuButton.setStyle(
                        "-fx-background-color: #da190b;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );
        menuButton.setOnMouseExited(e ->
                menuButton.setStyle(
                        "-fx-background-color: #f44336;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );

        // Layout
        if (newHighScoreText != null) {
            getChildren().addAll(titleText, newHighScoreText, scoreText,
                    highScoreText, restartButton, menuButton);
        } else {
            getChildren().addAll(titleText, scoreText, highScoreText,
                    restartButton, menuButton);
        }

        setSpacing(25);
        setPadding(new Insets(50));
        setAlignment(Pos.CENTER);
        setPrefSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);

        // Background based on win/lose
        String bgColor = won ?
                "linear-gradient(to bottom, #1a4d1a, #0d260d)" :
                "linear-gradient(to bottom, #4d1a1a, #260d0d)";
        setStyle("-fx-background-color: " + bgColor + ";");
    }

    // Getters
    public Button getRestartButton() {
        return restartButton;
    }

    public Button getMenuButton() {
        return menuButton;
    }

    public boolean isVictory() {
        return isVictory;
    }
}