package cs151.project3.blackjack.view;

import cs151.project3.blackjack.model.Card;
import cs151.project3.blackjack.model.Rank;
import cs151.project3.blackjack.model.Suit;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/**
 * Renders a single playing card with authentic design:
 *   - corner ranks (top-left + bottom-right rotated)
 *   - large center suit
 *   - cream-white background (not harsh white)
 *   - drop shadow for depth on the felt
 */
public class CardView extends StackPane {

    private static final double CARD_WIDTH = 78;
    private static final double CARD_HEIGHT = 110;

    // Refined color palette
    private static final String CARD_BG = "#faf6e9";           // cream, not pure white
    private static final String CARD_BORDER = "#1a1a1a";       // near-black
    private static final String CARD_BACK_BG = "#1a3a6e";      // deep navy
    private static final String CARD_BACK_PATTERN = "#d4af37"; // antique gold
    private static final String COLOR_RED = "#9b3232";         // burgundy red
    private static final String COLOR_BLACK = "#0d0d0d";       // soft black

    public CardView(Card card, boolean faceDown) {
        setPrefSize(CARD_WIDTH, CARD_HEIGHT);
        setMinSize(CARD_WIDTH, CARD_HEIGHT);
        setMaxSize(CARD_WIDTH, CARD_HEIGHT);
        setAlignment(Pos.CENTER);

        // Subtle drop shadow — makes the card feel like it's resting on the felt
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

        // Card surface — cream white with thin dark border
        setStyle(
                "-fx-background-color: " + CARD_BG + ";" +
                        "-fx-border-color: " + CARD_BORDER + ";" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;"
        );

        // Top-left corner: small rank + suit, vertically stacked
        VBox topCorner = makeCornerLabel(rankText, suitText, inkColor);
        StackPane.setAlignment(topCorner, Pos.TOP_LEFT);
        StackPane.setMargin(topCorner, new javafx.geometry.Insets(6, 0, 0, 6));

        // Bottom-right corner: same, rotated 180 degrees (like a real card)
        VBox bottomCorner = makeCornerLabel(rankText, suitText, inkColor);
        bottomCorner.setRotate(180);
        StackPane.setAlignment(bottomCorner, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(bottomCorner, new javafx.geometry.Insets(0, 6, 6, 0));

        // Center: large suit symbol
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
                "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + color + ";"
        );

        Label suitLabel = new Label(suit);
        suitLabel.setStyle(
                "-fx-font-size: 12px;" +
                        "-fx-text-fill: " + color + ";"
        );

        VBox box = new VBox(-2, rankLabel, suitLabel);
        box.setAlignment(Pos.CENTER);
        return box;
    }

    private void renderFaceDown() {
        // Patterned card back — navy with gold ornament suggestion
        setStyle(
                "-fx-background-color: " + CARD_BACK_BG + ";" +
                        "-fx-border-color: " + CARD_BACK_PATTERN + ";" +
                        "-fx-border-width: 2;" +
                        "-fx-background-radius: 6;" +
                        "-fx-border-radius: 6;"
        );

        // Decorative center ornament
        Label ornament = new Label("\u2666");  // diamond mark as a simple monogram
        ornament.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-text-fill: " + CARD_BACK_PATTERN + ";"
        );

        getChildren().clear();
        getChildren().add(ornament);
    }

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