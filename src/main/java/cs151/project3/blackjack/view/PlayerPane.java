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

// shows one player's area: name, status, cards, hand value, money/bet
public class PlayerPane extends VBox {

    private final Label nameLabel;
    private final Label statusLabel;
    private final Label valueLabel;
    private final Label moneyLabel;
    private final HBox cardRow;
    private final boolean isDealer;

    private static final String COLOR_CREAM = "#faf6e9";
    private static final String COLOR_GOLD = "#d4af37";
    private static final String COLOR_GOLD_DARK = "#b8860b";
    private static final String COLOR_BURGUNDY = "#c44545";
    private static final String COLOR_BLUE = "#7898d4";
    private static final String COLOR_GRAY = "#a8b2a8";
    private static final String COLOR_PANE_BG = "#0f3a1f";

    private static final double PANE_WIDTH = 260;
    private static final double PANE_HEIGHT = 285;
    private static final double DEALER_PANE_WIDTH = 360;
    private static final double DEALER_PANE_HEIGHT = 250;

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

        // fix pref/min/max to the same value so JavaFX doesn't stretch the pane
        if (isDealer) {
            setPrefSize(DEALER_PANE_WIDTH, DEALER_PANE_HEIGHT);
            setMinSize(DEALER_PANE_WIDTH, DEALER_PANE_HEIGHT);
            setMaxSize(DEALER_PANE_WIDTH, DEALER_PANE_HEIGHT);
        } else {
            setPrefSize(PANE_WIDTH, PANE_HEIGHT);
            setMinSize(PANE_WIDTH, PANE_HEIGHT);
            setMaxSize(PANE_WIDTH, PANE_HEIGHT);
        }

        DropShadow shadow = new DropShadow();
        shadow.setRadius(8);
        shadow.setOffsetY(3);
        shadow.setColor(Color.color(0, 0, 0, 0.5));
        setEffect(shadow);

        nameLabel = new Label();
        nameLabel.setStyle(
                "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 18px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + COLOR_CREAM + ";"
        );

        // status style is set dynamically in update() since it changes per state
        statusLabel = new Label();

        valueLabel = new Label();
        valueLabel.setStyle(
                "-fx-font-family: 'Georgia', 'Palatino', serif;" +
                        "-fx-font-size: 14px;" +
                        "-fx-text-fill: " + COLOR_CREAM + ";"
        );

        moneyLabel = new Label();
        moneyLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + COLOR_GOLD + ";"
        );

        // dealer pane is shorter so give the card row less reserved height
        cardRow = new HBox(-12); // slight overlap so cards don't overflow
        cardRow.setAlignment(Pos.CENTER);
        cardRow.setMinHeight(isDealer ? 95 : 125);
        cardRow.setPrefWidth(isDealer ? DEALER_PANE_WIDTH - 30 : PANE_WIDTH - 30);
        cardRow.setMaxWidth(isDealer ? DEALER_PANE_WIDTH - 30 : PANE_WIDTH - 30);

        setSpacing(7);
        setAlignment(Pos.TOP_CENTER);
        getChildren().addAll(nameLabel, statusLabel, cardRow, valueLabel, moneyLabel);
        setStyle(STYLE_NORMAL);
    }

    public void update(Player player, boolean hideSecondCard, boolean isCurrentTurn) {
        nameLabel.setText(player.getName());

        PlayerState state = player.getState();
        statusLabel.setText(formatStatus(state));
        statusLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + statusColor(state) + ";" +
                        "-fx-font-style: italic;"
        );

        // hide value when dealer still has a face-down card
        if (hideSecondCard && player.getHand().size() >= 2) {
            valueLabel.setText("Value: ?");
        } else {
            valueLabel.setText("Value: " + player.getHandValue());
        }

        // dealer doesn't have money/bet so skip that row for them
        if (!isDealer && player instanceof Bettable) {
            Bettable b = (Bettable) player;
            moneyLabel.setText("$" + b.getMoney() + "   Bet: $" + b.getCurrentBet());
            moneyLabel.setVisible(true);
        } else {
            moneyLabel.setText("");
            moneyLabel.setVisible(false);
        }

        cardRow.getChildren().clear();
        int index = 0;
        for (Card card : player.getHand()) {
            boolean faceDown = isDealer && hideSecondCard && index == 1;
            cardRow.getChildren().add(new CardView(card, faceDown));
            index++;
        }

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
            case PLAYING:  return "playing";
            case STANDING: return "standing";
            case BUSTED:   return "busted!";
            case BLACKJACK: return "BLACKJACK!";
            default:       return "";
        }
    }

    private String statusColor(PlayerState state) {
        if (state == null) return COLOR_GRAY;
        switch (state) {
            case PLAYING:  return COLOR_GRAY;
            case STANDING: return COLOR_BLUE;
            case BUSTED:   return COLOR_BURGUNDY;
            case BLACKJACK: return COLOR_GOLD;
            default:       return COLOR_GRAY;
        }
    }
}