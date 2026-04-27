package cs151.project3.blackjack.controller;

import cs151.project3.app.SceneRouter;
import cs151.project3.blackjack.logic.BlackjackEngine;
import cs151.project3.blackjack.model.Card;
import cs151.project3.blackjack.model.ComputerPlayer;
import cs151.project3.blackjack.model.Dealer;
import cs151.project3.blackjack.model.HumanPlayer;
import cs151.project3.blackjack.model.Player;
import cs151.project3.blackjack.model.PlayerState;
import cs151.project3.blackjack.view.BlackjackGameView;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextInputDialog;

import java.util.ArrayList;
import java.util.List;

/**
 * Glue between the BlackjackGameView and the BlackjackEngine.
 *
 * Responsibilities:
 *   - listen to view events (Hit / Stand / Place Bet / Save)
 *   - call the engine
 *   - re-render the view from the new state
 *   - drive bot + dealer turns automatically after a human action
 *
 * IMPORTANT: this controller has NO game rules. It only orchestrates.
 *
 * NOTE: Peep's BlackjackEngine is still in progress — several methods we'd
 * like to call don't exist yet (e.g., getPlayers(), placeBet(), settleRound()).
 * For now we keep our own references to the player objects and use fake/local
 * setup. The TODO comments mark every place that needs a real engine call
 * once Peep's API is finalized.
 */
public class BlackjackGameController {

    private final BlackjackGameView view;
    private final SceneRouter router;

    private BlackjackEngine engine;

    // We keep direct refs so the view can render even before engine exposes
    // a getPlayers() method. Once Peep adds it, replace these with engine
    // queries.
    private HumanPlayer human;
    private ComputerPlayer bot1;
    private ComputerPlayer bot2;
    private Dealer dealer;

    private boolean roundOver = false;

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
        // Build players locally for now.
        human = new HumanPlayer("You");
        bot1 = new ComputerPlayer("Bot 1");
        bot2 = new ComputerPlayer("Bot 2");
        dealer = new Dealer();

        engine = new BlackjackEngine();
        // TODO (Peep): expose engine.setPlayers(List<Player>) or pass via constructor.
        // For now the engine's `players` field is private and we can't populate it,
        // so engine.startRound() won't fully work yet. UI will still render fine.

        beginBettingPhase();
    }

    public void loadGame(String saveStateString) {
        // TODO (Peep): BlackjackSaveCodec.decode(saveStateString) -> GameState
        // For now, just start a new game and show a placeholder message.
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
        renderAll(true); // hide dealer's hole card
    }

    private void beginPlayingPhase() {
        // TODO (Peep): engine.startRound() should deal cards once players are wired in.
        // engine.startRound();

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
        // TODO (Peep): once engine has getCurrentPlayer() backed by real players:
        // engine.playerHit(engine.getCurrentPlayer());
        // For now: act on `human` directly so the UI flow can be tested.
        try {
            engine.playerHit(human);
        } catch (Exception ex) {
            view.setStatusText("(engine.playerHit failed: " + ex.getMessage() + ")");
        }

        renderAll(true);

        if (human.getState() == PlayerState.BUSTED) {
            view.setStatusText("You busted!");
            playBotsAndDealer();
        }
    }

    private void onStand() {
        if (engine == null || roundOver) return;
        try {
            engine.playerStand(human);
        } catch (Exception ex) {
            view.setStatusText("(engine.playerStand failed: " + ex.getMessage() + ")");
        }
        renderAll(true);
        playBotsAndDealer();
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
        try {
            human.placeBet(amount);
        } catch (IllegalArgumentException ex) {
            view.setStatusText(ex.getMessage());
            return;
        }
        // TODO (Jhomar): bots should also place bets. Either auto-bet some default
        // here, or let the engine handle bot betting in startRound().
        bot1.placeBet(50);
        bot2.placeBet(50);

        beginPlayingPhase();
    }

    private void onSave() {
        // TODO (Jhomar): BlackjackSaveCodec.encode(engine.getState()) -> String
        String saveString = "{\"todo\":\"save codec not implemented yet\"}";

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

    // ---------- Bot / dealer auto-play ----------

    /**
     * After the human acts, run through bots and dealer automatically.
     * Each "tick" is just: ask shouldHit(), call engine, re-render.
     */
    private void playBotsAndDealer() {
        // Bot 1
        playAutomatedPlayer(bot1);
        // Bot 2
        playAutomatedPlayer(bot2);
        // Dealer
        playAutomatedPlayer(dealer);

        // TODO (Peep): engine.settleRound() — compares hands, calls
        // winBet()/loseBet() on each Bettable. For now, just end with a
        // placeholder message.
        endRound("Round complete. (Win/loss settlement TBD by engine.)");
    }

    private void playAutomatedPlayer(Player p) {
        // Each automated player has a shouldHit() method (ComputerPlayer + Dealer).
        // We don't have a shared interface for it yet — that's an OOP improvement
        // Peep can make later (e.g., a HitDecider interface).
        while (p.getState() == PlayerState.PLAYING && shouldAutoHit(p)) {
            try {
                engine.playerHit(p);
            } catch (Exception ex) {
                break;
            }
        }
        if (p.getState() == PlayerState.PLAYING) {
            try {
                engine.playerStand(p);
            } catch (Exception ex) {
                // ignore — UI will reflect whatever state we ended in
            }
        }
        renderAll(true);
    }

    private boolean shouldAutoHit(Player p) {
        if (p instanceof ComputerPlayer) return ((ComputerPlayer) p).shouldHit();
        if (p instanceof Dealer)         return ((Dealer) p).shouldHit();
        return false;
    }

    // ---------- Rendering helpers ----------

    private void renderAll(boolean hideDealerHoleCard) {
        Player current;
        try {
            current = engine.getCurrentPlayer();
        } catch (Exception ex) {
            current = null; // engine may not have players wired yet
        }

        List<Player> centerRow = new ArrayList<>();
        if (bot1 != null) centerRow.add(bot1);
        if (human != null) centerRow.add(human);
        if (bot2 != null) centerRow.add(bot2);
        view.renderPlayers(centerRow, current);

        if (dealer != null) {
            view.updateDealer(dealer, hideDealerHoleCard, dealer == current);
        }
    }

    private void updateTurnDisplay() {
        Player current;
        try {
            current = engine.getCurrentPlayer();
        } catch (Exception ex) {
            current = null;
        }
        if (current != null) {
            view.setTurnText(current.getName() + "'s turn");
        } else {
            view.setTurnText("");
        }
    }
}
