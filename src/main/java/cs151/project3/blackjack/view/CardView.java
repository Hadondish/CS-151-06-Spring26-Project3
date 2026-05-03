package cs151.project3.blackjack.view;

import cs151.project3.blackjack.model.Card;
import cs151.project3.blackjack.model.Rank;
import cs151.project3.blackjack.model.Suit;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

// renders one playing card - either face up or face down
public class CardView extends StackPane {

    private static final double CARD_WIDTH = 78;
    private static final double CARD_HEIGHT = 110;

    private static final String CARD_BG = "#faf6e9";
    private static final String CARD_BORDER = "#1a1a1a";
    private static final String CARD_BACK_BG = "#1a3a6e";
    private static final String CARD_BACK_COLOR = "#d4af37";
    private static final String COLOR_RED = "#9b3232";
    private static final String COLOR_BLACK = "#0d0d0d";

    public CardView(Card card, boolean faceDown) {
        setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        setMinSize(CARD_WIDTH, CARD_HEIGHT);
        setMaxSize(CARD_WIDTH, CARD_HEIGHT);
        setAlignment(Pos.CENTER);

        DropShadow shadow = new DropShadow();
        shadow.setRadius(4);
        shadow.setOffsetY(2);
        shadow.setColor(Color.color(0, 0, 0, 0.4));
        setEffect(shadow);

        if (faceDown || card == null) {
            renderFaceDown();
        } else {
            renderFaceUp(card);
        }
    }

    private void renderFaceUp(Card card) {
        String rankText = getRankSymbol(card.getRank());
        String suitText = getSuitSymbol(card.getSuit());
        boolean isRed = card.getSuit() == Suit.HEARTS || card.getSuit() == Suit.DIAMONDS;
        String inkColor = isRed ? COLOR_RED : COLOR_BLACK;

        setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                        "-fx-border-color: " + CARD_BORDER + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;"
        );

        // top-left corner rank/suit
        VBox topCorner = makeCornerLabel(rankText, suitText, inkColor);
        StackPane.setAlignment(topCorner, Pos.TOP_LEFT);
        StackPane.setMargin(topCorner, new javafx.geometry.Insets(6, 0, 0, 6));

        // bottom-right corner is the same but rotated 180 like a real card
        VBox bottomCorner = makeCornerLabel(rankText, suitText, inkColor);
        bottomCorner.setRotate(180);
        StackPane.setAlignment(bottomCorner, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(bottomCorner, new javafx.geometry.Insets(0, 6, 6, 0));

        Label centerSuit = new Label(suitText);
        centerSuit.setStyle(
                "-fx-font-size: 36px;" +
                        "-fx-text-fill: " + inkColor + ";"
        );
        StackPane.setAlignment(centerSuit, Pos.CENTER);

        getChildren().clear();
        getChildren().addAll(centerSuit, topCorner, bottomCorner);
    }

    private VBox makeCornerLabel(String rank, String suit, String color) {
        Label rankLabel = new Label(rank);
        rankLabel.setStyle(
                "-fx-font-size: 11px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + color + ";"
        );

        Label suitLabel = new Label(suit);
        suitLabel.setStyle(
                "-fx-font-size: 10px;" +
                "-fx-text-fill: " + color + ";"
        );

        VBox box = new VBox(0, rankLabel, suitLabel);
        box.setAlignment(Pos.CENTER);

        // IMPORTANT: stops VBox from stretching across the whole card
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        return box;
    }
    private void renderFaceDown() {
        setStyle(
                "-fx-background-color: " + CARD_BACK_BG + ";" +
                        "-fx-border-color: " + CARD_BACK_COLOR + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;"
        );

        Label ornament = new Label("\u2666");
        ornament.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-text-fill: " + CARD_BACK_COLOR + ";"
        );

        getChildren().clear();
        getChildren().add(ornament);
    }

    // maps Rank enum to short display string
    private String getRankSymbol(Rank rank) {
        if (rank == null) return "?";
        switch (rank) {
            case ACE:   return "A";
            case TWO:   return "2";
            case THREE: return "3";
            case FOUR:  return "4";
            case FIVE:  return "5";
            case SIX:   return "6";
            case SEVEN: return "7";
            case EIGHT: return "8";
            case NINE:  return "9";
            case TEN:   return "10";
            case JACK:  return "J";
            case QUEEN: return "Q";
            case KING:  return "K";
            default:    return "?";
        }
    }

    // maps Suit enum to unicode symbol
    private String getSuitSymbol(Suit suit) {
        if (suit == null) return "?";
        switch (suit) {
            case HEARTS:   return "\u2665";
            case DIAMONDS: return "\u2666";
            case CLUBS:    return "\u2663";
            case SPADES:   return "\u2660";
            default:       return "?";
        }
    }
}