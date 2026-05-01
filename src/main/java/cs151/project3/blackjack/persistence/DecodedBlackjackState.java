package cs151.project3.blackjack.persistence;

import java.util.ArrayList;
import java.util.List;

import cs151.project3.blackjack.model.Card;
import cs151.project3.blackjack.model.Player;

public class DecodedBlackjackState {
    private final List<Player> players;
    private final List<Card> deck;
    private final int currentPlayerIndex;

    public DecodedBlackjackState(List<Player> players, List<Card> deck, int currentPlayerIndex) {
        this.players = new ArrayList<>(players);
        this.deck = new ArrayList<>(deck);
        this.currentPlayerIndex = currentPlayerIndex;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public List<Card> getDeck() {
        return deck;
    }

    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }
}