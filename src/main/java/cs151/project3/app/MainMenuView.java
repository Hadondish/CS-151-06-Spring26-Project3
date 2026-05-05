package cs151.project3.app;

import cs151.project3.manager.model.ScoreEntry;
import cs151.project3.manager.service.HighScoreService;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

public class MainMenuView {

    private HBox root;

    public MainMenuView(SceneRouter router) {

        // left side: top scores
        VBox scoresPanel = buildScoresPanel();

        // right side: game buttons
        VBox gamesPanel = buildGamesPanel(router);

        // wider cards so the two-column layout fills the screen better
        scoresPanel.setPrefWidth(450);
        scoresPanel.setMaxWidth(500);

        gamesPanel.setPrefWidth(550);
        gamesPanel.setMaxWidth(600);

        // same height keeps the two cards balanced
        scoresPanel.setMinHeight(420);
        gamesPanel.setMinHeight(420);

        // let both cards share the horizontal space
        HBox.setHgrow(scoresPanel, Priority.ALWAYS);
        HBox.setHgrow(gamesPanel, Priority.ALWAYS);

        root = new HBox(25, scoresPanel, gamesPanel);
        root.setAlignment(Pos.TOP_CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #1e1e1e;");
    }

    private VBox buildScoresPanel() {
        Label header = new Label("High Scores");

        // increased to match the CS 151 Project 3 title size
        header.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label bjTitle = new Label("Blackjack");
        bjTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: gold;");
        VBox bjList = makeScoreList(ScoreEntry.GAME_BLACKJACK);

        Label snakeTitle = new Label("Snake");
        snakeTitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: gold;");
        VBox snakeList = makeScoreList(ScoreEntry.GAME_SNAKE);

        // slightly more spacing so the larger header does not feel cramped
        VBox panel = new VBox(16, header, bjTitle, bjList, snakeTitle, snakeList);
        panel.setAlignment(Pos.TOP_LEFT);
        panel.setPadding(new Insets(25));
        panel.setStyle("-fx-background-color: #2a2a2a; -fx-background-radius: 8;");
        return panel;
    }

    private VBox makeScoreList(String game) {
        VBox list = new VBox(7);
        list.setPadding(new Insets(4, 0, 12, 12));

        List<ScoreEntry> top = HighScoreService.getTopScores(game, 5);

        if (top.isEmpty()) {
            Label none = new Label("(no scores yet)");
            none.setStyle("-fx-font-size: 14px; -fx-text-fill: lightgray;");
            list.getChildren().add(none);
            return list;
        }

        int rank = 1;
        for (ScoreEntry e : top) {
            Label row = new Label(rank + ". " + e.getUsername() + " - " + e.getScore());
            row.setStyle("-fx-font-size: 16px; -fx-text-fill: lightgray;");
            list.getChildren().add(row);
            rank++;
        }

        return list;
    }

    private VBox buildGamesPanel(SceneRouter router) {
        Label title = new Label("CS 151 Project 3");
        title.setStyle("-fx-font-size: 34px; -fx-font-weight: bold; -fx-text-fill: white;");

        Label subtitle = new Label("Select your game below");
        subtitle.setStyle("-fx-font-size: 16px; -fx-text-fill: lightgray;");

        Button blackjackBtn = makeGameButton("Play Blackjack");
        Button snakeBtn = makeGameButton("Play Snake Game");
        Button game3Btn = makeGameButton("Play Game 3");
        Button game4Btn = makeGameButton("Play Game 4");

        blackjackBtn.setOnAction(e -> router.showBlackjackMenu());
        snakeBtn.setOnAction(e -> router.showSnakeGame());
        game3Btn.setOnAction(e -> router.showEmptyGame("Game 3"));
        game4Btn.setOnAction(e -> router.showEmptyGame("Game 4"));

        // increased spacing so the content feels proportional to the larger card
        VBox panel = new VBox(20, title, subtitle, blackjackBtn, snakeBtn, game3Btn, game4Btn);
        panel.setAlignment(Pos.CENTER);
        panel.setPadding(new Insets(30));
        panel.setStyle("-fx-background-color: #2a2a2a; -fx-background-radius: 8;");
        return panel;
    }

    private Button makeGameButton(String text) {
        Button b = new Button(text);

        // larger buttons to better match the wider right card
        b.setStyle("-fx-font-size: 18px; -fx-pref-width: 340px; -fx-pref-height: 45px;");

        return b;
    }

    public Region getRoot() {
        return root;
    }
}