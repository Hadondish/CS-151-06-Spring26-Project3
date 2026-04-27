package cs151.project3.blackjack.view;

import cs151.project3.app.SceneRouter;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Blackjack menu — dramatic title and refined entry buttons.
 * Aesthetic matches the game scene (deep emerald felt + antique gold).
 */
public class BlackjackMenuView {

    private static final String COLOR_CREAM = "#faf6e9";
    private static final String COLOR_GOLD = "#d4af37";
    private static final String COLOR_GOLD_DARK = "#b8860b";
    private static final String COLOR_BUTTON_BG = "#1a3322";
    private static final String COLOR_BUTTON_BG_HOVER = "#264a31";

    private static final String FELT_GRADIENT =
            "-fx-background-color: radial-gradient(" +
                    "center 50% 50%, radius 70%, " +
                    "#1f6d3e 0%, #144d2a 60%, #061a0e 100%" +
                    ");";

    private final VBox root;

    public BlackjackMenuView(SceneRouter router) {

        // Decorative card-suit flourish above title
        Label flourish = new Label("\u2660  \u2665  \u2666  \u2663");
        flourish.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-text-fill: " + COLOR_GOLD + ";" +
                        "-fx-letter-spacing: 8px;"
        );
        DropShadow flourishGlow = new DropShadow();
        flourishGlow.setRadius(8);
        flourishGlow.setColor(Color.web(COLOR_GOLD, 0.6));
        flourish.setEffect(flourishGlow);

        // Title — large serif with gold glow
        Label title = new Label("Blackjack");
        title.setStyle(
                "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 64px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + COLOR_CREAM + ";" +
                        "-fx-font-style: italic;"
        );
        DropShadow titleGlow = new DropShadow();
        titleGlow.setRadius(20);
        titleGlow.setColor(Color.web(COLOR_GOLD, 0.5));
        titleGlow.setOffsetY(2);
        title.setEffect(titleGlow);

        // Subtitle in cream
        Label subtitle = new Label("— a refined card game —");
        subtitle.setStyle(
                "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 16px;" +
                        "-fx-text-fill: " + COLOR_GOLD + ";" +
                        "-fx-font-style: italic;"
        );

        // Decorative divider line
        Label divider = new Label("\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500\u2500");
        divider.setStyle("-fx-text-fill: " + COLOR_GOLD_DARK + ";");

        // Buttons
        Button startBtn = makeMenuButton("Start New Game");
        startBtn.setOnAction(e -> router.showBlackjackGame());

        Button loadBtn = makeMenuButton("Load Saved Game");
        loadBtn.setOnAction(e -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Load Blackjack Game");
            dialog.setHeaderText("Paste your save state string:");
            dialog.setContentText("Save state:");
            dialog.showAndWait().ifPresent(saveString -> {
                String trimmed = saveString.trim();
                if (trimmed.isEmpty()) {
                    showError("Save state string cannot be empty.");
                    return;
                }
                try {
                    router.showBlackjackGameFromSave(trimmed);
                } catch (Exception ex) {
                    showError("Could not load save: " + ex.getMessage());
                }
            });
        });

        VBox buttonGroup = new VBox(14, startBtn, loadBtn);
        buttonGroup.setAlignment(Pos.CENTER);

        root = new VBox(20, flourish, title, subtitle, divider, buttonGroup);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(60));
        root.setStyle(FELT_GRADIENT);
    }

    private Button makeMenuButton(String text) {
        Button btn = new Button(text);
        btn.setPrefWidth(260);
        btn.setPrefHeight(50);

        String baseStyle =
                "-fx-background-color: " + COLOR_BUTTON_BG + ";" +
                        "-fx-text-fill: " + COLOR_GOLD + ";" +
                        "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + COLOR_GOLD_DARK + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: " + COLOR_BUTTON_BG_HOVER + ";" +
                        "-fx-text-fill: " + COLOR_CREAM + ";" +
                        "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 16px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-color: " + COLOR_GOLD + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-border-radius: 8;" +
                        "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));

        DropShadow btnShadow = new DropShadow();
        btnShadow.setRadius(6);
        btnShadow.setOffsetY(2);
        btnShadow.setColor(Color.color(0, 0, 0, 0.5));
        btn.setEffect(btnShadow);

        return btn;
    }

    public VBox getRoot() { return root; }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText("Error");
        alert.showAndWait();
    }
}