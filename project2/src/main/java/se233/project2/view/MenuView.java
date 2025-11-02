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
 * Main menu view
 */
public class MenuView extends VBox {
    private Button startButton;
    private Button exitButton;
    private Text titleText;
    private Text instructionsText;

    public MenuView() {
        // Title
        titleText = new Text("CONTRA BOSS FIGHTS");
        titleText.setFont(Font.font("Arial", FontWeight.BOLD, 48));
        titleText.setFill(Color.RED);
        titleText.setStroke(Color.WHITE);
        titleText.setStrokeWidth(2);

        // Instructions
        String instructions = "Controls:\n" +
                "Arrow Keys / WASD - Move\n" +
                "SPACE - Jump\n" +
                "Z / J - Shoot\n" +
                "DOWN - Prone";
        instructionsText = new Text(instructions);
        instructionsText.setFont(Font.font("Arial", FontWeight.NORMAL, 18));
        instructionsText.setFill(Color.WHITE);
        instructionsText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        // Start button
        startButton = new Button("START GAME");
        startButton.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        startButton.setPrefWidth(200);
        startButton.setPrefHeight(50);
        startButton.setStyle(
                "-fx-background-color: #4CAF50;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );

        // Hover effect
        startButton.setOnMouseEntered(e ->
                startButton.setStyle(
                        "-fx-background-color: #45a049;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );
        startButton.setOnMouseExited(e ->
                startButton.setStyle(
                        "-fx-background-color: #4CAF50;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );

        // Exit button
        exitButton = new Button("EXIT");
        exitButton.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        exitButton.setPrefWidth(150);
        exitButton.setPrefHeight(40);
        exitButton.setStyle(
                "-fx-background-color: #f44336;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 10;" +
                        "-fx-cursor: hand;"
        );

        exitButton.setOnMouseEntered(e ->
                exitButton.setStyle(
                        "-fx-background-color: #da190b;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );
        exitButton.setOnMouseExited(e ->
                exitButton.setStyle(
                        "-fx-background-color: #f44336;" +
                                "-fx-text-fill: white;" +
                                "-fx-background-radius: 10;" +
                                "-fx-cursor: hand;"
                )
        );

        // Layout
        getChildren().addAll(titleText, instructionsText, startButton, exitButton);
        setSpacing(30);
        setPadding(new Insets(50));
        setAlignment(Pos.CENTER);
        setPrefSize(Constants.SCREEN_WIDTH, Constants.SCREEN_HEIGHT);
        setStyle("-fx-background-color: linear-gradient(to bottom, #1a1a2e, #0f0f1e);");
    }

    // Getters for buttons (to set event handlers in controller)
    public Button getStartButton() {
        return startButton;
    }

    public Button getExitButton() {
        return exitButton;
    }
}
