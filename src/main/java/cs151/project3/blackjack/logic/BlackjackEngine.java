package cs151.project3.blackjack.logic;

import cs151.project3.blackjack.model.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;

public class BlackjackEngine {

    private List<Player> players;
    private List<Card> deck;
    private int currentPlayerIndex;

    public BlackjackEngine() {
        players = new ArrayList<Player>();
        deck = new ArrayList<Card>();
        currentPlayerIndex = 0;
    }

    public void addDefaultPlayers() {
        players.clear();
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

        if (players.isEmpty()) {
            throw new IllegalStateException("No players have been added");
        }

        if (!hasDealer()) {
            throw new IllegalStateException("A dealer must be added to start the game");
        }

        // Create and shuffle the deck for the new round
        initializeDeck();

        // Clear players' hands and reset their states
        for (Player p : players) {
            p.clearHand();
            p.setState(PlayerState.PLAYING);
        }

        // Deal initial cards to each player
        dealInitialCards();
        markInitialBlackjacks();
        currentPlayerIndex = 0;

        // if someone initially has a blackjack, we skip
        if (getCurrentPlayer().getState() != PlayerState.PLAYING) {
            advanceTurn();
        }
    }

    // Shuffles the deck using Collections.shuffle for randomness
    public void shuffleDeck() {
        Collections.shuffle(deck);
    }

    // Draws a card from the "top" of the deck (end of the list) and returns it
    public Card draw() {
        if (deck.isEmpty()) {
            throw new IllegalStateException("Deck is empty");
        }
        return deck.remove(deck.size() - 1);
    }

    /**
     *  Checks for blackjacks at beginning of game
     */
    private void markInitialBlackjacks() {
        for (Player player : players) {
            if (player.getHand().size() == 2 && player.getHandValue() == 21) {
                player.setState(PlayerState.BLACKJACK);
            }
        }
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
        return new ArrayList<>(players);
    }

    // Returns the current player whose turn it is to act
    public Player getCurrentPlayer() {
        if (players.isEmpty()) {
            throw new IllegalStateException("No players available");
        }
        if (currentPlayerIndex < 0 || currentPlayerIndex >= players.size()) {
            throw new IllegalStateException("Current player index is invalid");
        }
        return players.get(currentPlayerIndex);
    }

    public HumanPlayer getHumanPlayer() {
    for (Player player : players) {
        if (player instanceof HumanPlayer human) {
            return human;
        }
    }
        throw new IllegalStateException("No human player found");
    }

    public boolean isHumanTurn() {
        return getCurrentPlayer() instanceof HumanPlayer
            && getCurrentPlayer().getState() == PlayerState.PLAYING;
    }

    // Controller helper method to handle when the human player chooses to hit. It updates the player's hand and checks if they busted. If the player busts, it advances the turn to the next player and continues the round.
    public void handleHumanHit() {
        Player current = getCurrentPlayer();

        if (!(current instanceof HumanPlayer) || current.getState() != PlayerState.PLAYING) {
            throw new IllegalStateException("It is not a valid human turn");
        }

        playerHit(current);

        if (current.getState() != PlayerState.PLAYING) {
            advanceTurn();
            continueRound();
        }
    }

    // Controller helper method to handle when the human player chooses to stand. It updates the player's state and advances the turn to the next player, which will be processed in continueRound()
    public void handleHumanStand() {

        Player current = getCurrentPlayer();
        if (!(current instanceof HumanPlayer) || current.getState() != PlayerState.PLAYING) {
            throw new IllegalStateException("It is not a valid human turn");
        }

        // Makes the player stand and then advances the turn to the next player, which will be processed in continueRound()
        playerStand(current);
        advanceTurn();
        continueRound();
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
        if (player.getState() != PlayerState.PLAYING) {
            throw new IllegalStateException("Player cannot hit when not in PLAYING state");
        }

        player.addCard(draw());

        // Bust if over 21 after the hit or stand if exactly 21
        if (player.getHandValue() > 21) {
            player.setState(PlayerState.BUSTED);
        }  else if (player.getHandValue() == 21) {
            player.setState(PlayerState.STANDING); // auto-stand on 21
        }
    }

    // Player stands, so we update their state and move to the next player
    public void playerStand(Player player) {

        if (player.getState() != PlayerState.PLAYING) {
            throw new IllegalStateException("Player cannot stand when not in PLAYING state");
        }

        player.setState(PlayerState.STANDING);
    }

    // Advances the turn to the next player who is still playing (not stood or busted)
    public void advanceTurn() {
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

    private boolean hasDealer() {
        for (Player player : players) {
            if (player instanceof Dealer) {
                return true;
            }
        }
        return false;
    }

    // Continues the round by processing AI and dealer turns until it's the human player's turn or the round ends
    public void continueRound() {
    while (!isRoundOver()) {
        Player current = getCurrentPlayer();

        if (current.getState() != PlayerState.PLAYING) {
            advanceTurn();
            continue;
        }

        // Controller will handle human player's turn, so we only process AI and dealer turns here
        if (current instanceof HumanPlayer) {
            return;
        }

        // For AI and dealer, we automatically decide their actions based on their logic
        if (current instanceof ComputerPlayer ai) {
            // AI decides whether to hit or stand based on its hand value and some randomness
            if (ai.shouldHit()) {
                playerHit(ai);
                // After the hit, if the AI is busted, we need to advance the turn to skip their next action
                if (ai.getState() != PlayerState.PLAYING) {
                    advanceTurn();
                } else {
                    continue; // If still playing, let them decide again in the next loop iteration
                }
            } else {
                // if not hitting, then standing
                playerStand(ai);
                advanceTurn();
            }
        } else if (current instanceof Dealer dealer) {
            if (dealer.shouldHit()) {
                playerHit(dealer);
                if (dealer.getState() != PlayerState.PLAYING) {
                    advanceTurn();
                } else {
                    continue;
                }
            } else {
                playerStand(dealer);
                advanceTurn();
            }
        }
    }
        // Once all players have either stood or busted, we settle the round by comparing each player's hand against the dealer's hand and updating their bets accordingly
        settleRound();
    }

    // Settle bets for all players based on the dealer's hand and the outcome of the round
    public void settleRound() {

        if (!isRoundOver()) {
            throw new IllegalStateException("Cannot settle round before it is over");
        }

        Dealer dealer = getDealer();
        int dealerValue = dealer.getHandValue();
        boolean dealerBusted = dealer.getState() == PlayerState.BUSTED;
        boolean dealerBlackjack = dealer.getState() == PlayerState.BLACKJACK;

        for (Player player : players) {
            if (player instanceof Bettable bettable && !(player instanceof Dealer)) {
                int playerValue = player.getHandValue();
                boolean playerBusted = player.getState() == PlayerState.BUSTED;
                boolean playerBlackjack = player.getState() == PlayerState.BLACKJACK;

                if (playerBusted) {
                    bettable.loseBet();
                } else if (playerBlackjack && dealerBlackjack) {
                    bettable.pushBet();
                } else if (playerBlackjack) {
                    bettable.winBet();
                } else if (dealerBlackjack) {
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

    public boolean isGameOver() {
        for (Player player : players) {
            if (player instanceof HumanPlayer human) {
                if (human.getMoney() <= 0) {
                    return true; // Game over if human player runs out of money
                }
            }
        }
        return false;
    }

    // SAVE METHODS
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    public void setCurrentPlayerIndex(int index) {
        if (index < 0 || index >= players.size()) {
            throw new IllegalArgumentException("Invalid player index: " + index);
        }
        this.currentPlayerIndex = index;
    }

    public void setDeck(List<Card> deck) {
        this.deck = new ArrayList<>(deck);
    }

    public List<Card> getDeck() {
        return new ArrayList<>(deck);
    }

    public void setPlayers(List<Player> players) {
        this.players = new ArrayList<>(players);
    }

}