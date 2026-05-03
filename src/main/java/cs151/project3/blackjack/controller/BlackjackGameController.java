package cs151.project3.blackjack.controller;

import cs151.project3.app.SceneRouter;
import cs151.project3.blackjack.logic.BlackjackEngine;
import cs151.project3.blackjack.model.Bettable;
import cs151.project3.blackjack.model.ComputerPlayer;
import cs151.project3.blackjack.model.Dealer;
import cs151.project3.blackjack.model.HumanPlayer;
import cs151.project3.blackjack.model.Player;
import cs151.project3.blackjack.model.PlayerState;
import cs151.project3.blackjack.persistence.BlackjackSaveManager;
import cs151.project3.blackjack.view.BlackjackGameView;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// connects the game view to the engine
// listens to button clicks, calls the engine, then updates the view
public class BlackjackGameController {

    private final BlackjackGameView view;
    private final SceneRouter router;

    private BlackjackEngine engine;

    // shortcut references to the players so we don't have to look them up every time
    private HumanPlayer human;
    private ComputerPlayer bot1;
    private ComputerPlayer bot2;
    private Dealer dealer;

    private boolean roundOver = false;

    // remember each player's money before the round ends so we can show how much they won/lost
    private final Map<Player, Integer> moneyBeforeSettlement = new HashMap<>();

    public BlackjackGameController(BlackjackGameView view, SceneRouter router) {
        this.view = view;
        this.router = router;
        wireButtons();
    }

    private void wireButtons() {
        view.onHit(this::onHit);
        view.onStand(this::onStand);
        view.onPlaceBet(this::onPlaceBet);
        view.onSave(this::onSave);
    }

    public void startNewGame() {
        engine = new BlackjackEngine();
        engine.createHumanPlayer("You");
        engine.createAIPlayer("Bot 1");
        engine.createAIPlayer("Bot 2");
        engine.createDealer();

        // grab the players in order: human, bot1, bot2, dealer
        List<Player> players = engine.getPlayers();
        human  = (HumanPlayer)    players.get(0);
        bot1   = (ComputerPlayer) players.get(1);
        bot2   = (ComputerPlayer) players.get(2);
        dealer = (Dealer)         players.get(3);

        beginBettingPhase();
    }

    public void loadGame(String saveStateString) {
        engine = new BlackjackEngine();
        BlackjackSaveManager manager = new BlackjackSaveManager(engine);

        try {
            manager.loadFromString(saveStateString);
        } catch (Exception ex) {
            // bad save string, just start a new game
            startNewGame();
            view.setStatusText("Could not load save: " + ex.getMessage());
            return;
        }

        // grab references to the loaded players
        List<Player> players = engine.getPlayers();
        human  = (HumanPlayer)    players.get(0);
        bot1   = (ComputerPlayer) players.get(1);
        bot2   = (ComputerPlayer) players.get(2);
        dealer = (Dealer)         players.get(3);

        if (engine.isRoundOver()) {
            // round was finished, go back to betting
            beginBettingPhase();
            view.setStatusText("Game loaded. Place your bet.");
        } else {
            // round in progress, resume where we left off
            roundOver = false;
            view.setBettingEnabled(false);
            boolean humanTurn = engine.getCurrentPlayer() == human
                    && human.getState() == PlayerState.PLAYING;
            view.setHitStandEnabled(humanTurn);
            updateTurnDisplay();
            renderAll(true);
            view.setStatusText("Game loaded.");
        }
    }

    private void beginBettingPhase() {
        roundOver = false;
        view.setTurnText("Place your bet to begin the round");
        view.setStatusText("");
        view.setHitStandEnabled(false);
        view.setBettingEnabled(true);
        view.clearBetInput();
        renderAll(true);
    }

    private void beginPlayingPhase() {
        // reset this so hit/stand work in the next round
        roundOver = false;

        // deal the cards
        engine.startRound();

        view.setBettingEnabled(false);
        view.setHitStandEnabled(true);
        updateTurnDisplay();
        renderAll(true);
    }

    private void endRound(String resultText) {
        roundOver = true;
        view.setTurnText("Round over");
        view.setStatusText(resultText);
        view.setHitStandEnabled(false);
        view.setBettingEnabled(true);
        // pass false so dealer's hidden card flips face up
        renderAll(false);
    }

    private void onHit() {
        if (engine == null || roundOver) return;

        engine.playerHit(human);
        renderAll(true);

        if (human.getState() == PlayerState.BUSTED) {
            view.setStatusText("You busted!");
            playRestOfRound();
        }
    }

    private void onStand() {
        if (engine == null || roundOver) return;

        engine.playerStand(human);
        renderAll(true);
        playRestOfRound();
    }

    private void onPlaceBet(String input) {
        int amount;
        try {
            amount = Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            view.setStatusText("Bet must be a whole number.");
            return;
        }
        if (amount <= 0) {
            view.setStatusText("Bet must be positive.");
            return;
        }
        if (amount > human.getMoney()) {
            view.setStatusText("You don't have enough money for that bet.");
            return;
        }

        try {
            human.placeBet(amount);
        } catch (IllegalArgumentException ex) {
            view.setStatusText(ex.getMessage());
            return;
        }

        // bots auto-bet $50 (or whatever they have left)
        autoBetForBot(bot1, 50);
        autoBetForBot(bot2, 50);

        beginPlayingPhase();
    }

    private void autoBetForBot(ComputerPlayer bot, int desiredAmount) {
        int amount = Math.min(desiredAmount, bot.getMoney());
        if (amount > 0) {
            try {
                bot.placeBet(amount);
            } catch (IllegalArgumentException ignored) {
                // bot ran out of money, skip their bet
            }
        }
    }

    private void onSave() {
        if (engine == null) return;

        // ask the save manager for the save string
        BlackjackSaveManager manager = new BlackjackSaveManager(engine);
        String saveString = manager.saveToString();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Save Game");
        alert.setHeaderText("Copy this string to load the game later:");

        TextArea ta = new TextArea(saveString);
        ta.setEditable(false);
        // wrap=false so newlines stay intact when the user copies the text
        ta.setWrapText(false);
        ta.setPrefRowCount(8);
        ta.setPrefColumnCount(60);
        alert.getDialogPane().setContent(ta);
        alert.showAndWait();
    }

    // after the human is done, run bots and dealer turns, then settle
    private void playRestOfRound() {
        // remember everyone's money before settling
        moneyBeforeSettlement.clear();
        for (Player p : engine.getPlayers()) {
            if (p instanceof Bettable b) {
                // current bet is already taken out of money, add it back to get the real total
                moneyBeforeSettlement.put(p, b.getMoney() + b.getCurrentBet());
            }
        }

        playAutomatedPlayer(bot1);
        playAutomatedPlayer(bot2);
        playAutomatedPlayer(dealer);

        engine.settleRound();

        endRound(buildResultMessage());
    }

    private void playAutomatedPlayer(Player p) {
        while (p.getState() == PlayerState.PLAYING && shouldAutoHit(p)) {
            engine.playerHit(p);
        }
        if (p.getState() == PlayerState.PLAYING) {
            engine.playerStand(p);
        }
        renderAll(true);
    }

    private boolean shouldAutoHit(Player p) {
        if (p instanceof ComputerPlayer cp) return cp.shouldHit();
        if (p instanceof Dealer d)          return d.shouldHit();
        return false;
    }

    // build the message shown at the end of the round
    private String buildResultMessage() {
        Integer before = moneyBeforeSettlement.get(human);
        if (before == null) return "Round complete.";

        int after = human.getMoney();
        int delta = after - before;

        if (human.getState() == PlayerState.BUSTED) {
            return "You busted. Lost $" + Math.abs(delta) + ".";
        }
        if (delta > 0) return "You won $" + delta + "!";
        if (delta < 0) return "You lost $" + Math.abs(delta) + ".";
        return "Push, bet returned.";
    }

    private void renderAll(boolean hideDealerHoleCard) {
        Player current = (engine != null) ? safeCurrentPlayer() : null;

        // center row order: bot1, you, bot2
        List<Player> centerRow = new ArrayList<>();
        if (bot1 != null)  centerRow.add(bot1);
        if (human != null) centerRow.add(human);
        if (bot2 != null)  centerRow.add(bot2);

        view.renderPlayers(centerRow, current);

        if (dealer != null) {
            view.updateDealer(dealer, hideDealerHoleCard, dealer == current);
        }
    }

    private Player safeCurrentPlayer() {
        try {
            return engine.getCurrentPlayer();
        } catch (Exception e) {
            // happens during betting before cards are dealt
            return null;
        }
    }

    private void updateTurnDisplay() {
        Player current = safeCurrentPlayer();
        if (current != null) {
            String name = current.getName();
            String turnText = name.equals("You") ? "Your turn" : name + "'s turn";
            view.setTurnText(turnText);
        } else {
            view.setTurnText("");
        }
    }
}