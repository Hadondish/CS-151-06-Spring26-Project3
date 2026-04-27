package cs151.project3.blackjack.view;

import cs151.project3.blackjack.model.Player;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.function.Consumer;

/**
 * Main blackjack game scene. Aesthetic: refined casino — deep emerald felt
 * with antique gold accents and serif typography for branding.
 */
public class BlackjackGameView {

    // Refined casino palette
    private static final String COLOR_CREAM = "#faf6e9";
    private static final String COLOR_GOLD = "#d4af37";
    private static final String COLOR_GOLD_DARK = "#b8860b";
    private static final String COLOR_BUTTON_BG = "#1a3322";
    private static final String COLOR_BUTTON_BG_HOVER = "#264a31";
    private static final String COLOR_BUTTON_BG_DISABLED = "#2a2e2a";

    // Radial gradient: brighter green pooling in the center, darker at the edges
    // Mimics overhead lighting on real felt
    private static final String FELT_GRADIENT =
            "-fx-background-color: radial-gradient(" +
                    "center 50% 40%, radius 75%, " +
                    "#1f6d3e 0%, #144d2a 60%, #061a0e 100%" +
                    ");";

    private final BorderPane root;
    private final PlayerPane dealerPane;
    private final HBox playersRow;
    private final Label statusLabel;
    private final Label turnLabel;
    private final Button hitButton;
    private final Button standButton;
    private final TextField betField;
    private final Button placeBetButton;
    private final Button saveButton;
    private final PlayerPane leftPlayerPane;
    private final PlayerPane centerPlayerPane;
    private final PlayerPane rightPlayerPane;

    public BlackjackGameView() {
        root = new BorderPane();
        root.setPadding(new Insets(28));
        root.setStyle(FELT_GRADIENT);

        // ---------- TOP: dealer ----------
        dealerPane = new PlayerPane(true);
        VBox topBox = new VBox(dealerPane);
        topBox.setAlignment(Pos.CENTER);
        topBox.setPadding(new Insets(0, 0, 20, 0));
        root.setTop(topBox);

        // ---------- CENTER: 3 players ----------
        leftPlayerPane = new PlayerPane(false);
        centerPlayerPane = new PlayerPane(false);
        rightPlayerPane = new PlayerPane(false);

        playersRow = new HBox(28, leftPlayerPane, centerPlayerPane, rightPlayerPane);
        playersRow.setAlignment(Pos.CENTER);
        root.setCenter(playersRow);

        // ---------- BOTTOM: status + controls ----------
        // Turn label — large gold serif
        turnLabel = new Label("");
        turnLabel.setStyle(
                "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 22px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + COLOR_GOLD + ";" +
                        "-fx-font-style: italic;"
        );
        DropShadow turnGlow = new DropShadow();
        turnGlow.setRadius(8);
        turnGlow.setColor(Color.web(COLOR_GOLD, 0.5));
        turnLabel.setEffect(turnGlow);

        // Status label — cream, lighter
        statusLabel = new Label("");
        statusLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + COLOR_CREAM + ";" +
                        "-fx-font-style: italic;"
        );

        // Buttons — dark with gold accents
        hitButton = makeCasinoButton("Hit", 100);
        standButton = makeCasinoButton("Stand", 100);
        placeBetButton = makeCasinoButton("Place Bet", 110);
        saveButton = makeCasinoButton("Save Game", 120);

        // Bet input — styled to match
        betField = new TextField();
        betField.setPromptText("Bet amount");
        betField.setPrefWidth(130);
        betField.setStyle(
                "-fx-background-color: " + COLOR_CREAM + ";" +
                        "-fx-text-fill: #1a1a1a;" +
                        "-fx-font-size: 13px;" +
                        "-fx-background-radius: 6;" +
                        "-fx-padding: 8;" +
                        "-fx-border-color: " + COLOR_GOLD_DARK + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 6;"
        );

        // Spacer between play controls and save button
        Label spacer = new Label("    ");

        HBox controlsRow = new HBox(12, hitButton, standButton, betField, placeBetButton, spacer, saveButton);
        controlsRow.setAlignment(Pos.CENTER);

        VBox bottomBox = new VBox(12, turnLabel, statusLabel, controlsRow);
        bottomBox.setAlignment(Pos.CENTER);
        bottomBox.setPadding(new Insets(20, 0, 0, 0));
        root.setBottom(bottomBox);
    }

    /**
     * Creates a casino-themed button — dark green background, gold border + text,
     * with hover and disabled states.
     */
    private Button makeCasinoButton(String text, double width) {
        Button btn = new Button(text);
        btn.setPrefWidth(width);
        btn.setPrefHeight(38);

        String baseStyle =
                "-fx-background-color: " + COLOR_BUTTON_BG + ";" +
                        "-fx-text-fill: " + COLOR_GOLD + ";" +
                        "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-color: " + COLOR_GOLD_DARK + ";" +
                        "-fx-border-width: 1.5;" +
                        "-fx-border-radius: 6;" +
                        "-fx-cursor: hand;";

        String hoverStyle = baseStyle.replace(COLOR_BUTTON_BG, COLOR_BUTTON_BG_HOVER)
                .replace(COLOR_GOLD_DARK, COLOR_GOLD);

        btn.setStyle(baseStyle);

        // Hover effect
        btn.setOnMouseEntered(e -> {
            if (!btn.isDisabled()) btn.setStyle(hoverStyle);
        });
        btn.setOnMouseExited(e -> {
            if (!btn.isDisabled()) btn.setStyle(baseStyle);
        });

        // Disabled state listener — refresh style on enable/disable
        btn.disabledProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                btn.setStyle(
                        "-fx-background-color: " + COLOR_BUTTON_BG_DISABLED + ";" +
                                "-fx-text-fill: #6a6a6a;" +
                                "-fx-font-family: 'Georgia', serif;" +
                                "-fx-font-size: 14px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-background-radius: 6;" +
                                "-fx-border-color: #4a4a4a;" +
                                "-fx-border-width: 1;" +
                                "-fx-border-radius: 6;"
                );
            } else {
                btn.setStyle(baseStyle);
            }
        });

        return btn;
    }

    public BorderPane getRoot() { return root; }

    public void renderPlayers(List<Player> players, Player currentPlayer) {
        if (players.size() >= 3) {
            leftPlayerPane.update(players.get(0), false, players.get(0) == currentPlayer);
            centerPlayerPane.update(players.get(1), false, players.get(1) == currentPlayer);
            rightPlayerPane.update(players.get(2), false, players.get(2) == currentPlayer);
        }
    }

    public void updateDealer(Player dealer, boolean hideSecondCard, boolean isCurrentTurn) {
        dealerPane.update(dealer, hideSecondCard, isCurrentTurn);
    }

    public void setTurnText(String text) { turnLabel.setText(text); }
    public void setStatusText(String text) { statusLabel.setText(text); }

    public void setHitStandEnabled(boolean enabled) {
        hitButton.setDisable(!enabled);
        standButton.setDisable(!enabled);
    }

    public void setBettingEnabled(boolean enabled) {
        betField.setDisable(!enabled);
        placeBetButton.setDisable(!enabled);
    }

    public void onHit(Runnable handler) { hitButton.setOnAction(e -> handler.run()); }
    public void onStand(Runnable handler) { standButton.setOnAction(e -> handler.run()); }
    public void onPlaceBet(Consumer<String> handler) {
        placeBetButton.setOnAction(e -> handler.accept(betField.getText()));
    }
    public void onSave(Runnable handler) { saveButton.setOnAction(e -> handler.run()); }

    public void clearBetField() { betField.clear(); }
    public void clearBetInput() { betField.clear(); }
}