package cs151.project3.blackjack.view;

import cs151.project3.blackjack.model.Bettable;
import cs151.project3.blackjack.model.Card;
import cs151.project3.blackjack.model.Player;
import cs151.project3.blackjack.model.PlayerState;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Displays one player's area with refined casino aesthetic:
 *   - cream-colored serif name (luxurious feel)
 *   - status color-coded (red bust, blue stand, gray playing)
 *   - drop shadow for depth on the felt
 *   - glowing gold border when it's their turn
 */
public class PlayerPane extends VBox {

    private final Label nameLabel;
    private final Label statusLabel;
    private final Label valueLabel;
    private final Label moneyLabel;
    private final HBox cardRow;
    private final boolean isDealer;

    // Refined casino palette
    private static final String COLOR_CREAM = "#faf6e9";
    private static final String COLOR_GOLD = "#d4af37";
    private static final String COLOR_GOLD_DARK = "#b8860b";
    private static final String COLOR_BURGUNDY = "#c44545";
    private static final String COLOR_BLUE = "#7898d4";
    private static final String COLOR_GRAY = "#a8b2a8";
    private static final String COLOR_PANE_BG = "#0f3a1f";

    private static final double PANE_WIDTH = 200;
    private static final double PANE_HEIGHT = 270;
    private static final double DEALER_PANE_WIDTH = 320;
    private static final double DEALER_PANE_HEIGHT = 200;

    private static final String STYLE_NORMAL =
            "-fx-background-color: " + COLOR_PANE_BG + ";" +
                    "-fx-border-color: " + COLOR_GOLD_DARK + ";" +
                    "-fx-border-width: 1.5;" +
                    "-fx-border-radius: 10;" +
                    "-fx-background-radius: 10;" +
                    "-fx-padding: 14;";

    private static final String STYLE_ACTIVE =
            "-fx-background-color: " + COLOR_PANE_BG + ";" +
                    "-fx-border-color: " + COLOR_GOLD + ";" +
                    "-fx-border-width: 3;" +
                    "-fx-border-radius: 10;" +
                    "-fx-background-radius: 10;" +
                    "-fx-padding: 12.5;";

    public PlayerPane(boolean isDealer) {
        this.isDealer = isDealer;

        // Lock pane size — prevents JavaFX from stretching to fill its parent
        if (isDealer) {
            setPrefSize(DEALER_PANE_WIDTH, DEALER_PANE_HEIGHT);
            setMinSize(DEALER_PANE_WIDTH, DEALER_PANE_HEIGHT);
            setMaxSize(DEALER_PANE_WIDTH, DEALER_PANE_HEIGHT);
        } else {
            setPrefSize(PANE_WIDTH, PANE_HEIGHT);
            setMinSize(PANE_WIDTH, PANE_HEIGHT);
            setMaxSize(PANE_WIDTH, PANE_HEIGHT);
        }

        // Drop shadow makes the pane feel like it's floating slightly above the felt
        DropShadow shadow = new DropShadow();
        shadow.setRadius(8);
        shadow.setOffsetY(3);
        shadow.setColor(Color.color(0, 0, 0, 0.5));
        setEffect(shadow);

        // Name — Georgia serif for that refined casino feel
        nameLabel = new Label();
        nameLabel.setStyle(
                "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + COLOR_CREAM + ";"
        );

        // Status — color changes based on state
        statusLabel = new Label();
        // Style applied dynamically in update()

        // Value — cream, refined
        valueLabel = new Label();
        valueLabel.setStyle(
                "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + COLOR_CREAM + ";"
        );

        // Money — gold accent
        moneyLabel = new Label();
        moneyLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + COLOR_GOLD + ";"
        );

        // Card row
        cardRow = new HBox(8);
        cardRow.setAlignment(Pos.CENTER);
        cardRow.setMinHeight(118);

        setSpacing(7);
        setAlignment(Pos.TOP_CENTER);
        getChildren().addAll(nameLabel, statusLabel, cardRow, valueLabel, moneyLabel);
        setStyle(STYLE_NORMAL);
    }

    public void update(Player player, boolean hideSecondCard, boolean isCurrentTurn) {
        nameLabel.setText(player.getName());

        // Status text + color based on state
        PlayerState state = player.getState();
        statusLabel.setText(formatStatus(state));
        statusLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + statusColor(state) + ";" +
                        "-fx-font-style: italic;"
        );

        // Value (hide while dealer's hole card is hidden — would spoil things)
        if (hideSecondCard && player.getHand().size() >= 2) {
            valueLabel.setText("Value: ?");
        } else {
            valueLabel.setText("Value: " + player.getHandValue());
        }

        // Money / bet (only for Bettable players)
        if (!isDealer && player instanceof Bettable) {
            Bettable b = (Bettable) player;
            moneyLabel.setText("$" + b.getMoney() + "   Bet: $" + b.getCurrentBet());
            moneyLabel.setVisible(true);
        } else {
            moneyLabel.setText("");
            moneyLabel.setVisible(false);
        }

        // Cards
        cardRow.getChildren().clear();
        int index = 0;
        for (Card card : player.getHand()) {
            boolean faceDown = isDealer && hideSecondCard && index == 1;
            cardRow.getChildren().add(new CardView(card, faceDown));
            index++;
        }

        // Active turn highlight: gold border + subtle glow
        if (isCurrentTurn) {
            setStyle(STYLE_ACTIVE);
            Glow glow = new Glow(0.4);
            DropShadow goldGlow = new DropShadow();
            goldGlow.setRadius(15);
            goldGlow.setColor(Color.web("#d4af37", 0.7));
            goldGlow.setInput(glow);
            setEffect(goldGlow);
        } else {
            setStyle(STYLE_NORMAL);
            DropShadow shadow = new DropShadow();
            shadow.setRadius(8);
            shadow.setOffsetY(3);
            shadow.setColor(Color.color(0, 0, 0, 0.5));
            setEffect(shadow);
        }
    }

    private String formatStatus(PlayerState state) {
        if (state == null) return "";
        switch (state) {
            case PLAYING:  return "— playing —";
            case STANDING: return "— standing —";
            case BUSTED:   return "— busted —";
            default:       return "";
        }
    }

    private String statusColor(PlayerState state) {
        if (state == null) return COLOR_GRAY;
        switch (state) {
            case PLAYING:  return COLOR_GRAY;
            case STANDING: return COLOR_BLUE;
            case BUSTED:   return COLOR_BURGUNDY;
            default:       return COLOR_GRAY;
        }
    }
}