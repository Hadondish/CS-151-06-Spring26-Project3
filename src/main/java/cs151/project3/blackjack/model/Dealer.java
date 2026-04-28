package cs151.project3.blackjack.model;

public class Dealer extends Player {

    public Dealer() {
        super("Dealer");
    }

    public Dealer(String name) {
        super(name);
    }

    public boolean shouldHit() {
        return getHandValue() <= 17;
    }
}