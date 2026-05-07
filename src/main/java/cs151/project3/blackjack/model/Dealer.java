package cs151.project3.blackjack.model;

public class Dealer extends Player {

    public Dealer() {
        super("Dealer");
    }

    public Dealer(String name) {
        super(name);
    }

    public boolean shouldHit() {
        return (getHandValue() < 17) || (getHandValue() == 17 && isSoft());
    }

    private boolean isSoft() {
        int value = 0;
        int aceCount = 0;

        for (Card card : getHand()) {
            value += card.getValue(); // assume Ace = 11 initially
            if (card.getRank() == Rank.ACE) {
                aceCount++;
            }
        }

        // Reduce Ace values from 11 to 1 if we're over 21, but keep track of how many Aces we have
        while (value > 21 && aceCount > 0) {
            value -= 10;
            aceCount--;
        }

        // If there's still an Ace counted as 11, it's a soft hand
        return aceCount > 0;
    }
}