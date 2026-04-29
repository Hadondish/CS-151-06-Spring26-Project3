package cs151.project3.app;

import javafx.application.Application;
import javafx.stage.Stage;

// Main entry point of the JavaFX application
public class MainApp extends Application {

    // Constants for window title and size
    public static final String APP_TITLE = "CS 151 Project 3 — Game Manager";
    public static final double WINDOW_WIDTH = 1000;
    public static final double WINDOW_HEIGHT = 700;

    // This method is automatically called when the JavaFX app starts
    @Override
    public void start(Stage stage) {

        // Create a SceneRouter to manage switching between screens (menu, games, etc.)
        // We pass in the main window (stage) so it can control what is displayed
        SceneRouter router = new SceneRouter(stage);

        // Set basic window properties
        stage.setTitle(APP_TITLE);        // window title (top bar)
        stage.setWidth(WINDOW_WIDTH);    // window width
        stage.setHeight(WINDOW_HEIGHT);  // window height

        // Show the first screen (Blackjack menu for now)
        // Later this can be login or main menu
        router.showBlackjackMenu();

        // Make the window visible
        stage.show();
    }

    // Standard Java main method
    public static void main(String[] args) {
        // Launches the JavaFX application
        // This will eventually call start(Stage stage)
        launch(args);
    }
}