package cs151.project3.blackjack.logic;

import cs151.project3.blackjack.model.*;
import java.util.ArrayList;
import java.util.List;

public class BlackjackEngine {

    private List<Player> players;
    private List<Card> deck;
    private int currentPlayerIndex;

    public BlackjackEngine() {
        players = new ArrayList<>();
    }

    public void addDefaultPlayers() {
        createHumanPlayer("You");
        createAIPlayer("Bot1");
        createAIPlayer("Bot2");
        createDealer();
    }

    // Creates an AI player with the given name and adds them to the list of players
    public void createAIPlayer(String name) {
        ComputerPlayer aiPlayer = new ComputerPlayer(name);
        players.add(aiPlayer);
    }

    // Creates a dealer and adds them to the list of players (Default name is "Dealer")
    public void createDealer() {
        Dealer dealer = new Dealer();
        players.add(dealer);
    }

    // Creates a human player with the given name and adds them to the list of players
    public void createHumanPlayer(String name) {
        HumanPlayer humanPlayer = new HumanPlayer(name);
        players.add(humanPlayer);
    }

    // Initializes the deck with 52 standard cards and shuffles it
    private void initializeDeck() {
        deck = new ArrayList<Card>();
        for (Suit suit : Suit.values()) {
            for (Rank rank : Rank.values()) {
                deck.add(new Card(suit, rank));
            }
        }
        shuffleDeck();
    }

    /**
     * Starts a new round of Blackjack. This method initializes the deck, clears players' hands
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

    // Shuffles the deck using Collections.shuffle for randomness
    public void shuffleDeck() {
        java.util.Collections.shuffle(deck);
    }

    // Draws a card from the "top" of the deck (end of the list) and returns it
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

    // Getters
    public List<Player> getPlayers() {
        return players;
    }

    // Returns the current player whose turn it is to act
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    // Helper method to find the dealer in the list of players
    private Dealer getDealer() {
        for (Player player : players) {
            if (player instanceof Dealer dealer) {
                return dealer;
            }
        }
        throw new IllegalStateException("No dealer found");
    }

    // Player hits, so we add a card to their hand and check if they busted
    public void playerHit(Player player) {
        player.addCard(draw());

        if (player.getHandValue() > 21) {
            player.setState(PlayerState.BUSTED);
        }
    }

    // Player stands, so we update their state and move to the next player
    public void playerStand(Player player) {
        player.setState(PlayerState.STANDING);
    }

    // Advances the turn to the next player who is still playing (not stood or busted)
    private void advanceTurn() {
    int count = players.size();

    for (int i = 0; i < count; i++) {
        currentPlayerIndex = (currentPlayerIndex + 1) % count;

        if (players.get(currentPlayerIndex).getState() == PlayerState.PLAYING) {
            return;
        }
    }
    }

    // Checks if the round is over by verifying if all players have either stood or busted
    public boolean isRoundOver() {
    for (Player player : players) {
        if (player.getState() == PlayerState.PLAYING) {
            return false;
        }
    }
    return true;
    }

    // Continues the round by processing AI and dealer turns until it's the human player's turn or the round ends
    public void continueRound() {
    while (!isRoundOver()) {
        Player current = getCurrentPlayer();

        if (current instanceof HumanPlayer) {
            return;
        }

        if (current instanceof ComputerPlayer ai) {
            if (ai.shouldHit()) {
                playerHit(ai);
                if (ai.getState() == PlayerState.PLAYING) {
                    return;
                }
            } else {
                playerStand(ai);
            }
        } else if (current instanceof Dealer dealer) {
            if (dealer.shouldHit()) {
                playerHit(dealer);
                if (dealer.getState() == PlayerState.PLAYING) {
                    continue;
                }
            } else {
                playerStand(dealer);
            }
        }

        advanceTurn();
    }

    settleRound();
    }

    // Settle bets for all players based on the dealer's hand and the outcome of the round
    public void settleRound() {
        Dealer dealer = getDealer();
        int dealerValue = dealer.getHandValue();
        boolean dealerBusted = dealer.getState() == PlayerState.BUSTED;

        for (Player player : players) {
            if (player instanceof Bettable bettable && !(player instanceof Dealer)) {
                int playerValue = player.getHandValue();
                boolean playerBusted = player.getState() == PlayerState.BUSTED;

                if (playerBusted) {
                    bettable.loseBet();
                } else if (dealerBusted) {
                    bettable.winBet();
                } else if (playerValue > dealerValue) {
                    bettable.winBet();
                } else if (playerValue < dealerValue) {
                    bettable.loseBet();
                } else {
                    bettable.pushBet(); 
                }
            }
        }
    }
}