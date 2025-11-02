package se233.project2.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Overlay UI that shows score and lives
 */
public class ScoreOverlay extends VBox {
    private Text scoreText;
    private Text livesText;
    private HBox livesBox;
    private int highScore = 0; // เก็บคะแนนสูงสุด

    public ScoreOverlay() {
        // Score text
        scoreText = new Text("Score: 0");
        scoreText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        scoreText.setFill(Color.WHITE);
        scoreText.setStroke(Color.BLACK);
        scoreText.setStrokeWidth(1);

        // Lives text
        livesText = new Text("Lives: ");
        livesText.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        livesText.setFill(Color.WHITE);
        livesText.setStroke(Color.BLACK);
        livesText.setStrokeWidth(1);

        // Lives box (hearts)
        livesBox = new HBox(5);
        livesBox.setAlignment(Pos.CENTER_LEFT);

        // Container for lives
        HBox livesContainer = new HBox(10);
        livesContainer.getChildren().addAll(livesText, livesBox);
        livesContainer.setAlignment(Pos.CENTER_LEFT);

        // Add to overlay
        getChildren().addAll(scoreText, livesContainer);
        setSpacing(10);
        setPadding(new Insets(10));
        setAlignment(Pos.TOP_LEFT);
        setMouseTransparent(true); // Don't block mouse events

        // Initialize with 3 lives
        updateLives(3);
    }

    /**
     * Update score display
     */
    public void updateScore(int score) {
        scoreText.setText("Score: " + score);

        // อัพเดท high score
        if (score > highScore) {
            highScore = score;
        }
    }

    /**
     * Update lives display with hearts
     */
    public void updateLives(int lives) {
        livesBox.getChildren().clear();

        for (int i = 0; i < lives; i++) {
            Text heart = new Text("♥");
            heart.setFont(Font.font("Arial", FontWeight.BOLD, 24));
            heart.setFill(Color.RED);
            heart.setStroke(Color.BLACK);
            heart.setStrokeWidth(1);
            livesBox.getChildren().add(heart);
        }
    }

    /**
     * ดึงคะแนนสูงสุด
     */
    public int getHighScore() {
        return highScore;
    }

    /**
     * รีเซ็ต high score (ถ้าต้องการ)
     */
    public void resetHighScore() {
        highScore = 0;
    }
}