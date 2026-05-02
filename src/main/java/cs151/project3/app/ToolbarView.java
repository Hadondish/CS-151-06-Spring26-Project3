package cs151.project3.app;

import javafx.scene.control.Button;
import javafx.scene.layout.HBox;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

// Kevin Tran
// This is the toolbar, which spans across screens with a button to go back to the Main Menu.
public class ToolbarView {

    private final HBox root;

    public ToolbarView(SceneRouter router) {

        root = new HBox(10);
        root.setPadding(new Insets(10));
        root.setAlignment(Pos.CENTER_LEFT);

        // Toolbar Coloring
        root.setStyle("-fx-background-color: #3a86d1;");

        // Main Menu Button 
        Button mainMenuButton = new Button("Main Menu");

        // Button should not take focus
        mainMenuButton.setFocusTraversable(false);

        mainMenuButton.setOnAction(e -> router.showMainMenu());

        

        root.getChildren().add(mainMenuButton);

        // ToolBar should not take away focus
        root.setFocusTraversable(false);
    }

    public HBox getRoot() {
        return root;
    }
}

