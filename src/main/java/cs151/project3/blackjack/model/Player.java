package cs151.project3.blackjack.model;

import java.util.ArrayList;
import java.util.List;

public abstract class Player {

    // Attributes
    private String name;
    private List<Card> hand;
    private PlayerState state;

    // Constructor
    public Player(String name) {
        this.name = name;
        this.hand = new ArrayList<>();
        this.state = PlayerState.PLAYING;
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public List<Card> getHand() {
        return new ArrayList<>(hand);
    }
    public PlayerState getState() {
        return state;
    }
    
    public void setState(PlayerState state) {
        this.state = state;
    }

    public void addCard(Card card) {
        hand.add(card);
    }

    public void clearHand() {   
        hand.clear();
    }

    public int getHandValue() {
        int total = 0;
        int aceCount = 0;

        for (Card card : hand) {
            total += card.getValue();
            if (card.getRank() == Rank.ACE) {
                aceCount++;
            } 
        }
        // Adjust for aces
        for (int i = 0; i < aceCount; i++) {
            if (total > 21) {
                total -= 10; // Convert ace from 11 to 1
            }
        }
        return total;
    }


}