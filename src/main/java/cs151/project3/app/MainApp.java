package cs151.project3.app;

import javafx.application.Application;
import javafx.stage.Stage; // Set the stage

public class MainApp extends Application {

    public static final String APP_TITLE = "CS 151 Project 3 — Game Manager";
    public static final double WINDOW_WIDTH = 1000;
    public static final double WINDOW_HEIGHT = 700;

    @Override
    public void start(Stage stage) {

        // Create router (handles ALL navigation)
        SceneRouter router = new SceneRouter(stage);

        // Window setup
        stage.setTitle(APP_TITLE);
        stage.setWidth(WINDOW_WIDTH);
        stage.setHeight(WINDOW_HEIGHT);

        // Start at the Login Screen, where user logs then.
        // Then if successful, go to Main Menu for game selections (Snake game or blackjack, or 2 more games in the future)
        router.showLogin();

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}

