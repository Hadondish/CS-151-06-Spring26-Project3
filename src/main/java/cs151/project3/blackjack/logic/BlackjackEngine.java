package cs151.project3.blackjack.logic;

import cs151.project3.blackjack.model.*;
import java.util.ArrayList;
import java.util.List;

public class BlackjackEngine {

    private List<Player> players;
    private List<Card> deck;
    private int currentPlayerIndex;

    public void startRound() {
        deck = new ArrayList<Card>();

        for (Player p : players) {
            p.clearHand();
            p.setState(PlayerState.PLAYING);
        }

        dealInitialCards();
        currentPlayerIndex = 0;
    }

    private void dealInitialCards() {
        for (int i = 0; i < 2; i++) {
            for (Player p : players) {
                p.addCard(deck.draw());
            }
        }
    }

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    public void playerHit(Player player) {
        player.addCard(deck.draw());

        if (player.getHandValue() > 21) {
            player.setState(PlayerState.BUSTED);
            advanceTurn();
        }
    }

    public void playerStand(Player player) {
        player.setState(PlayerState.STANDING);
        advanceTurn();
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