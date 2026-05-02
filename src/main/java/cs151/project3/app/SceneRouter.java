package cs151.project3.app;

import cs151.project3.blackjack.controller.BlackjackGameController;
import cs151.project3.blackjack.view.BlackjackGameView;
import cs151.project3.blackjack.view.BlackjackMenuView;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

// handles scene navigation. toolbar stays fixed at top, only the center swaps
public class SceneRouter {

    private final BorderPane root;
    private final Scene scene;

    public SceneRouter(Stage stage) {
        this.root = new BorderPane();
        this.scene = new Scene(root);

        // toolbar goes here once the manager teammate builds it:
        // root.setTop(new ToolbarView(this).getRoot());

        stage.setScene(scene);
    }

    // only swap the center so the toolbar stays visible
    private void setCenter(Node content) {
        root.setCenter(content);
    }

    public void showLogin() {
        // fill in once login screen is done
        throw new UnsupportedOperationException("LoginView not built yet");
    }

    public void showMainMenu() {
        // fill in once main menu is done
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
        // fill in once snake game is done
        throw new UnsupportedOperationException("SnakeGameView not built yet");
    }
}