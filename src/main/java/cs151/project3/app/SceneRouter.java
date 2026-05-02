package cs151.project3.app;

import cs151.project3.blackjack.controller.BlackjackGameController;
import cs151.project3.blackjack.view.BlackjackGameView;
import cs151.project3.blackjack.view.BlackjackMenuView;
import cs151.project3.snake.controller.SnakeGameController;
import cs151.project3.snake.logic.SnakeEngine;
import cs151.project3.snake.view.GameView;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

import java.util.function.Consumer;

// handles scene navigation. toolbar stays fixed at top, only the center swaps
public class SceneRouter {

    private final BorderPane root;
    private final Scene scene;

    private Consumer<KeyCode> keyHandler;
    private String currentUser;

    public SceneRouter(Stage stage) {
        this.root = new BorderPane();
        this.scene = new Scene(root);

        stage.setScene(scene);

        scene.setOnKeyPressed(e -> {
            if (keyHandler != null) {
                keyHandler.accept(e.getCode());
            }
        });

        // re-focus the center node on mouse click so keyboard input keeps working
        scene.setOnMouseClicked(e -> {
            if (root.getCenter() != null) {
                root.getCenter().requestFocus();
            }
        });
    }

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

    public void showMainMenu() {
        MainMenuView view = new MainMenuView(this);
        setCenter(view.getRoot());
        keyHandler = null;
    }

    public void showBlackjackMenu() {
        BlackjackMenuView menu = new BlackjackMenuView(this);
        setCenter(menu.getRoot());
        keyHandler = null;
    }

    public void showBlackjackGame() {
        BlackjackGameView view = new BlackjackGameView();
        BlackjackGameController controller = new BlackjackGameController(view, this);
        controller.startNewGame();
        setCenter(view.getRoot());
        keyHandler = null;
    }

    public void showBlackjackGameFromSave(String saveStateString) {
        BlackjackGameView view = new BlackjackGameView();
        BlackjackGameController controller = new BlackjackGameController(view, this);
        controller.loadGame(saveStateString);
        setCenter(view.getRoot());
        keyHandler = null;
    }

    public void showSnakeGame() {
        SnakeEngine engine = new SnakeEngine(20, 20);
        GameView view = new GameView(20, 20);
        SnakeGameController controller = new SnakeGameController(engine, view);
        controller.start();
        setCenter(view.getRoot());
        keyHandler = controller::changeDirection;

        // request focus so arrow key input works immediately
        Platform.runLater(() -> {
            view.getRoot().requestFocus();
            Platform.runLater(() -> view.getRoot().requestFocus());
        });
    }

    private void setCenter(Node node) {
        root.setCenter(node);
    }

    public String getCurrentUser() {
        return currentUser;
    }
}