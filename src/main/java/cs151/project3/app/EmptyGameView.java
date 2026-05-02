package cs151.project3.app;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

public class EmptyGameView {

    private VBox root;

    public EmptyGameView(SceneRouter router, String gameName) {

        Label title = new Label(gameName);
        title.setStyle("-fx-font-size: 30px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label message = new Label("This game is empty.");
        message.setStyle("-fx-font-size: 18px; -fx-text-fill: lightgray;");

        Button backBtn = new Button("Back to Main Menu");
        backBtn.setStyle("-fx-font-size: 16px; -fx-pref-width: 200px;");
        backBtn.setOnAction(e -> router.showMainMenu());

        root = new VBox(20, title, message, backBtn);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #1e1e1e;");
    }

    public VBox getRoot() {
        return root;
    }
}
