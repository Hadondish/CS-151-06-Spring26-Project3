package cs151.project3.app;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class MainMenuView {

    private VBox root;

    public MainMenuView(SceneRouter router) {

        // Add Main Menu Title
        Label title = new Label("CS 151 Project 3");
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: white;");

        // Add Sub menu line
        Label subtitle = new Label("Select your game below");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: lightgray;");

        // Buttons for snake game and blackjack
        Button snakeBtn = new Button("Play Snake Game");
        Button blackjackBtn = new Button("Play Blackjack");

        snakeBtn.setOnAction(e -> router.showSnakeGame());
        blackjackBtn.setOnAction(e -> router.showBlackjackMenu());

        snakeBtn.setStyle("-fx-font-size: 16px; -fx-pref-width: 200px;");
        blackjackBtn.setStyle("-fx-font-size: 16px; -fx-pref-width: 200px;");

        
        // Layout
        root = new VBox(15); // spacing between elements
        root.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                title,
                subtitle,
                snakeBtn,
                blackjackBtn
        );

        // Background Color
        root.setStyle("-fx-background-color: #1e1e1e;");
    }

    public VBox getRoot() {
        return root;
    }
}
