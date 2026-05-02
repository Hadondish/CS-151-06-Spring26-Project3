package cs151.project3.blackjack.controller;

import cs151.project3.app.SceneRouter;
import cs151.project3.blackjack.logic.BlackjackEngine;
import cs151.project3.blackjack.model.Bettable;
import cs151.project3.blackjack.model.ComputerPlayer;
import cs151.project3.blackjack.model.Dealer;
import cs151.project3.blackjack.model.HumanPlayer;
import cs151.project3.blackjack.model.Player;
import cs151.project3.blackjack.model.PlayerState;
import cs151.project3.blackjack.view.BlackjackGameView;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Glue between BlackjackGameView and BlackjackEngine.
 *
 * Responsibilities:
 *   - Listen to view events (Hit / Stand / Place Bet / Save)
 *   - Call the engine
 *   - Re-render the view from updated state
 *   - Drive bots and dealer automatically after the human acts
 *
 * The controller has NO game rules — only orchestration. All game logic
 * lives in the engine.
 *
 * Workaround note: BlackjackEngine.advanceTurn() is private, so this
 * controller drives bots/dealer manually using their shouldHit() methods.
 * Once advanceTurn() is exposed (or continueRound() is updated to skip
 * past non-PLAYING humans), this can be simplified to a single
 * engine.continueRound() call after the human's turn.
 */
public class BlackjackGameController {

    private final BlackjackGameView view;
    private final SceneRouter router;

    private BlackjackEngine engine;

    // Convenience handles into engine.getPlayers() — looked up after startRound().
    // Engine owns the real list; these are read-only references.
    private HumanPlayer human;
    private ComputerPlayer bot1;
    private ComputerPlayer bot2;
    private Dealer dealer;

    private boolean roundOver = false;

    // Track money before settlement so we can show "+$50 / -$50" feedback.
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

    // ---------- Entry points ----------

    public void startNewGame() {
        engine = new BlackjackEngine();
        engine.createHumanPlayer("You");
        engine.createAIPlayer("Bot 1");
        engine.createAIPlayer("Bot 2");
        engine.createDealer();

        // Cache typed references for convenience. Order matches addDefaultPlayers():
        // [HumanPlayer, ComputerPlayer, ComputerPlayer, Dealer]
        List<Player> players = engine.getPlayers();
        human  = (HumanPlayer)    players.get(0);
        bot1   = (ComputerPlayer) players.get(1);
        bot2   = (ComputerPlayer) players.get(2);
        dealer = (Dealer)         players.get(3);

        beginBettingPhase();
    }

    public void loadGame(String saveStateString) {
        // Save codec is not implemented yet. When ready, this method will
        // decode the string and restore engine state.
        startNewGame();
        view.setStatusText("Load not implemented yet — started a new game instead.");
    }

    // ---------- Phases ----------

    private void beginBettingPhase() {
        roundOver = false;
        view.setTurnText("Place your bet to begin the round");
        view.setStatusText("");
        view.setHitStandEnabled(false);
        view.setBettingEnabled(true);
        view.clearBetInput();
        renderAll(true); // hands are empty here, but keep the dealer hole-card flag consistent
    }

    private void beginPlayingPhase() {
        // Real card dealing happens here.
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
        view.setBettingEnabled(true); // ready for next round's bet
        renderAll(false); // reveal dealer's hole card
    }

    // ---------- Button handlers ----------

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

        // Auto-bet for bots (default $50 each, capped at their available money).
        // This is a temporary placeholder — proper bot betting strategy could
        // live in the engine or in ComputerPlayer.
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
                // bot is out of money — fine, they just won't bet this round
            }
        }
    }

    private void onSave() {
        // Save codec is not implemented yet. When ready, replace the placeholder
        // string below with: BlackjackSaveCodec.encode(engine.getState())
        String saveString = "(save not implemented yet)";

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Save Game");
        alert.setHeaderText("Copy this string to load the game later:");

        TextArea ta = new TextArea(saveString);
        ta.setEditable(false);
        ta.setWrapText(true);
        ta.setPrefRowCount(4);
        alert.getDialogPane().setContent(ta);
        alert.showAndWait();
    }

    // ---------- Auto-play after the human's turn ----------

    /**
     * After the human is done, drive bots and dealer through their turns,
     * then settle the round.
     *
     * Workaround: engine.advanceTurn() is private and engine.continueRound()
     * doesn't skip past a non-PLAYING human, so we drive automated players
     * directly using their shouldHit() methods.
     */
    private void playRestOfRound() {
        // Snapshot money before settlement for "+$X / -$X" feedback
        moneyBeforeSettlement.clear();
        for (Player p : engine.getPlayers()) {
            if (p instanceof Bettable b) {
                moneyBeforeSettlement.put(p, b.getMoney() + b.getCurrentBet());
                // (current bet is already deducted from money by placeBet, so
                // adding it back gives the player's pre-round balance)
            }
        }

        playAutomatedPlayer(bot1);
        playAutomatedPlayer(bot2);
        playAutomatedPlayer(dealer);

        // Settle bets — engine compares hands and calls winBet/loseBet/pushBet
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

    /**
     * Build a short summary of the round result, focused on the human player.
     * Looks at money delta vs the snapshot taken before settlement.
     */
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
        return "Push — bet returned.";
    }

    // ---------- Rendering helpers ----------

    private void renderAll(boolean hideDealerHoleCard) {
        Player current = (engine != null) ? safeCurrentPlayer() : null;

        // Center row order: Bot 1, You, Bot 2
        List<Player> centerRow = new ArrayList<>();
        if (bot1 != null)  centerRow.add(bot1);
        if (human != null) centerRow.add(human);
        if (bot2 != null)  centerRow.add(bot2);

        view.renderPlayers(centerRow, current);

        if (dealer != null) {
            // Reveal dealer's hole card once the round ends
            view.updateDealer(dealer, hideDealerHoleCard, dealer == current);
        }
    }

    private Player safeCurrentPlayer() {
        try {
            return engine.getCurrentPlayer();
        } catch (Exception e) {
            // engine.getCurrentPlayer() throws if startRound() hasn't been called
            // (during the betting phase before cards are dealt)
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