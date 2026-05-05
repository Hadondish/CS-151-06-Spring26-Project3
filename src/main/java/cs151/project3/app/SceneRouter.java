package cs151.project3.app;

import cs151.project3.blackjack.controller.BlackjackGameController;
import cs151.project3.blackjack.view.BlackjackGameView;
import cs151.project3.blackjack.view.BlackjackMenuView;

import cs151.project3.snake.controller.SnakeGameController;
import cs151.project3.snake.logic.SnakeEngine;
import cs151.project3.snake.view.GameView;

import cs151.project3.utils.AudioManager;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;
import javafx.scene.Node;


import javafx.application.Platform;
import java.util.function.Consumer;

public class SceneRouter {

    private final Stage stage;
    private final BorderPane root;
    private final Scene scene;

    private Consumer<KeyCode> keyHandler;
    private String currentUser;

    public SceneRouter(Stage stage) {
        this.stage = stage;
        this.root = new BorderPane();
        this.scene = new Scene(root);

        stage.setScene(scene);

        // Key press for scene
        scene.setOnKeyPressed(e -> {
            if (keyHandler != null) {
                keyHandler.accept(e.getCode());
            }
        });

        // Mouse click if focus is gone
        scene.setOnMouseClicked(e -> {
            if (root.getCenter() != null) {
                root.getCenter().requestFocus();
            }
        });
    }

    // Login
    public void showLogin() {
        LoginView view = new LoginView(this);
        setCenter(view.getRoot());
        keyHandler = null;
    }

    public void onLoginSuccess(String username) {
        this.currentUser = username;

        root.setTop(new ToolbarView(this).getRoot());
        showMainMenu();
    }

    // Create the main menu
    public void showMainMenu() {

        // stop any music that might be playing
        AudioManager.stop();
        MainMenuView view = new MainMenuView(this);
        setCenter(view.getRoot());
        keyHandler = null;
    }

    // Launch Blackjack
    public void showBlackjackMenu() {
        BlackjackMenuView menu = new BlackjackMenuView(this);
        setCenter(menu.getRoot());
        keyHandler = null;
    }

    public void showBlackjackGame() {
        BlackjackGameView view = new BlackjackGameView();
        BlackjackGameController controller =
                new BlackjackGameController(view, this);

        controller.startNewGame();

        setCenter(view.getRoot());
        keyHandler = null;
    }

    public void showBlackjackGameFromSave(String saveStateString) {
        BlackjackGameView view = new BlackjackGameView();
        BlackjackGameController controller =
                new BlackjackGameController(view, this);

        controller.loadGame(saveStateString);

        setCenter(view.getRoot());
        keyHandler = null;
    }

    // Launch Snake Game
    public void showSnakeGame() {

        // pass current user so snake records scores under their name
        SnakeEngine engine = new SnakeEngine(20, 20, currentUser);
        GameView view = new GameView(20, 20);

        SnakeGameController controller =
                new SnakeGameController(engine, view);

        controller.start();

        setCenter(view.getRoot());

        // Input
        keyHandler = controller::changeDirection;

        // Focus
        Platform.runLater(() -> {
            view.getRoot().requestFocus();

            Platform.runLater(() -> view.getRoot().requestFocus());

        });
    }

    public void showEmptyGame(String gameName) {
        EmptyGameView view = new EmptyGameView(this, gameName);
        setCenter(view.getRoot());
        keyHandler = null;
    }

    // Create helpers
    private void setCenter(javafx.scene.Node node) {
        root.setCenter(node);
    }

    public String getCurrentUser() {
        return currentUser;
    }
}