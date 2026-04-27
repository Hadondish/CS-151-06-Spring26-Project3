package cs151.project3.blackjack.logic;

import cs151.project3.blackjack.model.*;
import java.util.ArrayList;
import java.util.List;

public class BlackjackEngine {

    private List<Player> players;
    private List<Card> deck;
    private int currentPlayerIndex;

    /**
     * Constructor for BlackjackEngine. Initializes the list of players and the deck.
     */
    private void initializeDeck() {
        deck = new ArrayList<Card>();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                deck.add(new Card(suit, rank));
            }
        }
        java.util.Collections.shuffle(deck);
    }

    /**
     * Starts a new round of Blackjack. This method initializes the deck, clears players' hands,
     */
    public void startRound() {

        // Create and shuffle the deck for the new round
        initializeDeck();

        // Clear players' hands and reset their states
        for (Player p : players) {
            p.clearHand();
            p.setState(PlayerState.PLAYING);
        }

        // Deal initial cards to each player
        dealInitialCards();
        currentPlayerIndex = 0;
    }

    public Card draw() {
    if (deck.isEmpty()) {
        throw new IllegalStateException("Deck is empty");
    }
    return deck.remove(deck.size() - 1);
}

    /**
     * Deals the initial two cards to each player at the start of a round.
     */
    private void dealInitialCards() {
        for (int i = 0; i < 2; i++) {
            for (Player p : players) {
                p.addCard(draw());
            }
        }
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public void playerHit(Player player) {
        player.addCard(draw());

        if (player.getHandValue() > 21) {
            player.setState(PlayerState.BUSTED);
        }
    }

    public void playerStand(Player player) {
        player.setState(PlayerState.STANDING);
    }

    private void advanceTurn() {
    int count = players.size();

    for (int i = 0; i < count; i++) {
        currentPlayerIndex = (currentPlayerIndex + 1) % count;

        if (players.get(currentPlayerIndex).getState() == PlayerState.PLAYING) {
            return;
        }
    }

    // If we get here, no one is PLAYING → round is over
}
}