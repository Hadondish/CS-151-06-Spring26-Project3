package cs151.project3.blackjack.persistence;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

import cs151.project3.blackjack.logic.BlackjackEngine;
import cs151.project3.blackjack.model.Bettable;
import cs151.project3.blackjack.model.Card;
import cs151.project3.blackjack.model.ComputerPlayer;
import cs151.project3.blackjack.model.Dealer;
import cs151.project3.blackjack.model.HumanPlayer;
import cs151.project3.blackjack.model.Player;
import cs151.project3.blackjack.model.PlayerState;
import cs151.project3.blackjack.model.Rank;
import cs151.project3.blackjack.model.Suit;

// turns the game state into a string we can save, and turns it back into a game state when loaded
public class BlackjackSaveCodec {

    public String encode(BlackjackEngine engine) {
        StringBuilder sb = new StringBuilder();

        // engine state goes first
        sb.append("CURRENT=").append(engine.getCurrentPlayerIndex()).append("\n");
        sb.append("DECK=").append(encodeCards(engine.getDeck())).append("\n");

        // then each player on its own line
        for (Player player : engine.getPlayers()) {
            sb.append("PLAYER=").append(encodePlayer(player)).append("\n");
        }

        return sb.toString();
    }

    public DecodedBlackjackState decode(String data) {
        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException("Save string cannot be empty");
        }

        // if newlines got lost (text area wrapping, copy/paste issues),
        // put them back by splitting before each keyword
        String fixed = data
                .replace("CURRENT=", "\nCURRENT=")
                .replace("DECK=", "\nDECK=")
                .replace("PLAYER=", "\nPLAYER=");

        String[] lines = fixed.split("\\R");

        int currentPlayerIndex = 0;
        List<Card> deck = new ArrayList<>();
        List<Player> players = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();
            if (line.isBlank()) {
                continue;
            }

            if (line.startsWith("CURRENT=")) {
                currentPlayerIndex = Integer.parseInt(line.substring("CURRENT=".length()).trim());
            } else if (line.startsWith("DECK=")) {
                deck = decodeCards(line.substring("DECK=".length()).trim());
            } else if (line.startsWith("PLAYER=")) {
                players.add(decodePlayer(line.substring("PLAYER=".length()).trim()));
            } else {
                throw new IllegalArgumentException("Invalid save line: " + line);
            }
        }

        return new DecodedBlackjackState(players, deck, currentPlayerIndex);
    }

    private String encodePlayer(Player player) {
        String type = player.getClass().getSimpleName();
        String name = player.getName();
        String state = player.getState().name();

        // dealer doesn't bet, so default these to 0
        int money = 0;
        int currentBet = 0;

        if (player instanceof Bettable bettable) {
            money = bettable.getMoney();
            currentBet = bettable.getCurrentBet();
        }

        return type + "|" + name + "|" + state + "|" + money + "|" + currentBet + "|" + encodeCards(player.getHand());
    }

    private Player decodePlayer(String text) {

        // split on pipes, allow empty fields
        String[] parts = text.split("\\|", -1);

        // need 6 parts: type, name, state, money, bet, hand
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid player format: " + text);
        }

        String type = parts[0];
        String name = parts[1];
        PlayerState state = PlayerState.valueOf(parts[2]);
        int money = Integer.parseInt(parts[3]);
        int currentBet = Integer.parseInt(parts[4]);
        List<Card> hand = decodeCards(parts[5]);

        Player player;

        // make the right kind of player
        switch (type) {
            case "HumanPlayer":
                player = new HumanPlayer(name);
                break;
            case "ComputerPlayer":
                player = new ComputerPlayer(name);
                break;
            case "Dealer":
                player = new Dealer(name);
                break;
            default:
                throw new IllegalArgumentException("Unknown player type: " + type);
        }

        // restore hand and state
        player.clearHand();
        for (Card card : hand) {
            player.addCard(card);
        }
        player.setState(state);

        // restore money and bet for players that can bet
        if (player instanceof Bettable bettable) {
            // if the player went all-in, money is 0 but bet is positive
            // setCurrentBet checks bet against money, so we set money high first then put it back
            int safeMoney = Math.max(money, currentBet);
            bettable.setMoney(safeMoney);
            bettable.setCurrentBet(currentBet);
            if (safeMoney != money) {
                bettable.setMoney(money);
            }
        }

        return player;
    }

    // turn a list of cards into "SUIT-RANK,SUIT-RANK,..."
    private String encodeCards(List<Card> cards) {
        StringJoiner joiner = new StringJoiner(",");

        for (Card card : cards) {
            joiner.add(card.getSuit().name() + "-" + card.getRank().name());
        }

        return joiner.toString();
    }

    // turn "SUIT-RANK,SUIT-RANK,..." back into a list of cards
    private List<Card> decodeCards(String text) {
        List<Card> cards = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return cards;
        }

        String[] tokens = text.split(",");

        for (String token : tokens) {
            String[] parts = token.split("-");

            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid card format: " + token);
            }

            Suit suit = Suit.valueOf(parts[0]);
            Rank rank = Rank.valueOf(parts[1]);
            cards.add(new Card(suit, rank));
        }

        return cards;
    }
}