package cs151.project3.app;

import cs151.project3.blackjack.controller.BlackjackGameController;
import cs151.project3.blackjack.view.BlackjackGameView;
import cs151.project3.blackjack.view.BlackjackMenuView;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.Node;
import javafx.stage.Stage;

/**
 * Handles switching between scenes while keeping the persistent toolbar
 * visible (per project spec: toolbar must stay identical across all scenes
 * after login).
 *
 * Strategy: one root BorderPane is created ONCE.
 *   - top    = persistent toolbar (built by manager teammate later)
 *   - center = the current scene's content (swapped on navigation)
 *
 * Each "show*" method just replaces the center node — never the whole scene.
 */
public class SceneRouter {

    private final Stage stage;
    private final BorderPane root;
    private final Scene scene;

    public SceneRouter(Stage stage) {
        this.stage = stage;
        this.root = new BorderPane();
        this.scene = new Scene(root);

        // Toolbar slot — manager teammate will populate this after login.
        // For now it's empty. When ready:
        // root.setTop(new ToolbarView(this).getRoot());

        stage.setScene(scene);
    }

    /**
     * Replaces only the center content. Toolbar stays put.
     */
    private void setCenter(Node content) {
        root.setCenter(content);
    }

    public void showLogin() {
        throw new UnsupportedOperationException("LoginView not built yet");
    }

    public void showMainMenu() {
        throw new UnsupportedOperationException("MainMenuView not built yet");
    }

    public void showBlackjackMenu() {
        BlackjackMenuView menu = new BlackjackMenuView(this);
        setCenter(menu.getRoot());
    }

    public void showBlackjackGame() {
        BlackjackGameView view = new BlackjackGameView();
        BlackjackGameController controller = new BlackjackGameController(view, this);
        controller.startNewGame();
        setCenter(view.getRoot());
    }

    public void showBlackjackGameFromSave(String saveStateString) {
        BlackjackGameView view = new BlackjackGameView();
        BlackjackGameController controller = new BlackjackGameController(view, this);
        controller.loadGame(saveStateString);
        setCenter(view.getRoot());
    }

    public void showSnakeGame() {
        throw new UnsupportedOperationException("SnakeGameView not built yet");
    }
}