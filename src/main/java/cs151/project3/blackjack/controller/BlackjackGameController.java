package cs151.project3.blackjack.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import cs151.project3.manager.model.ScoreEntry;
import cs151.project3.manager.service.HighScoreService;
import cs151.project3.utils.AudioManager;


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
import cs151.project3.manager.model.ScoreEntry;
import cs151.project3.manager.service.HighScoreService;
import cs151.project3.utils.AudioManager;
import cs151.project3.utils.EncryptionUtils;
import javafx.animation.PauseTransition;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.util.Duration;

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

        // Play music
        AudioManager.playLoop("/audio/blackjack.mp3");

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

        String decrypted;

        try {
            decrypted = EncryptionUtils.decrypt(saveStateString);
        } catch (Exception e) {
            startNewGame();
            view.setStatusText("Invalid or corrupted save string.");
            return;
        }

        manager.loadFromString(decrypted);

        // Play music 
        AudioManager.playLoop("/audio/blackjack.mp3");

        // grab references to the loaded players
        List<Player> players = engine.getPlayers();
        human  = (HumanPlayer)    players.get(0);
        bot1   = (ComputerPlayer) players.get(1);
        bot2   = (ComputerPlayer) players.get(2);
        dealer = (Dealer)         players.get(3);

        if (engine.isRoundOver()) {
            beginBettingPhase();
            view.setStatusText("Game loaded. Place your bet.");
        } else {
            roundOver = false;
            view.setBettingEnabled(false);

            Player current = safeCurrentPlayer();

            boolean humanTurn = current == human
                    && human.getState() == PlayerState.PLAYING;

            view.setHitStandEnabled(humanTurn);

            if (humanTurn) {
                updateTurnDisplay();
                renderAll(shouldHideDealerHoleCard());
                view.setStatusText("Game loaded.");
            } else {
                view.setStatusText("Game loaded. Resuming: " +
                        (current == null ? "null" : current.getName()));
                resumeAutomatedRound(current);
            }
        }
    }

    private void resumeAutomatedRound(Player current) {
        moneyBeforeSettlement.clear();

        for (Player p : engine.getPlayers()) {
            if (p instanceof Bettable b) {
                moneyBeforeSettlement.put(p, b.getMoney() + b.getCurrentBet());
            }
        }

        if (current == null) {
            view.setStatusText("Could not resume turn.");
            renderAll(shouldHideDealerHoleCard());
            return;
        }

        if (current == human) {
            view.setTurnText("Your turn");
            view.setHitStandEnabled(true);
            renderAll(shouldHideDealerHoleCard(), human);
        } else if (current == bot1) {
            playAutomatedTurn(bot1, () ->
                    playAutomatedTurn(bot2, () ->
                            playAutomatedTurn(dealer, () -> {
                                engine.settleRound();
                                endRound(buildResultMessage());
                            })
                    )
            );
        } else if (current == bot2) {
            playAutomatedTurn(bot2, () ->
                    playAutomatedTurn(dealer, () -> {
                        engine.settleRound();
                        endRound(buildResultMessage());
                    })
            );
        } else if (current == dealer) {
            playAutomatedTurn(dealer, () -> {
                engine.settleRound();
                endRound(buildResultMessage());
            });
        } else {
            view.setStatusText("Unknown player turn: " + current.getName());
            renderAll(shouldHideDealerHoleCard());
        }
    }

    private void beginBettingPhase() {
        roundOver = false;
        view.setTurnText("Place your bet to begin the round");
        view.setStatusText("");
        view.setHitStandEnabled(false);
        view.setBettingEnabled(true);
        view.clearBetInput();
        renderAll(shouldHideDealerHoleCard());
    }

    private void beginPlayingPhase() {
        roundOver = false;
        engine.startRound();

        view.setBettingEnabled(false);

        Player current = safeCurrentPlayer();

        if (engine.isRoundOver()) {
            moneyBeforeSettlement.clear();
            for (Player p : engine.getPlayers()) {
                if (p instanceof Bettable b) {
                    moneyBeforeSettlement.put(p, b.getMoney() + b.getCurrentBet());
                }
            }

            engine.settleRound();
            endRound(buildResultMessage());
            return;
        }

        boolean humanTurn = current == human && human.getState() == PlayerState.PLAYING;

        view.setHitStandEnabled(humanTurn);
        updateTurnDisplay();
        renderAll(shouldHideDealerHoleCard());

        if (!humanTurn) {
            resumeAutomatedRound(current);
        }
    }

    private void endRound(String resultText) {

    if (engine.isGameOver()) {
        view.setTurnText("Game Over");
        view.setStatusText("You're out of money!");
        view.setHitStandEnabled(false);
        view.setBettingEnabled(false);
        renderAll(false);
        return;
    }

        roundOver = true;
        view.setTurnText("Round over");
        view.setStatusText(resultText);
        view.setHitStandEnabled(false);
        view.setBettingEnabled(true);
        renderAll(shouldHideDealerHoleCard());

        // save only real users, not the fallback "default" user
        String user = router == null ? null : router.getCurrentUser();

        if (user != null && !user.equals("default")) {
            HighScoreService.recordScore(
                    user,
                    ScoreEntry.GAME_BLACKJACK,
                    human.getMoney());
        }
    }

    private void onHit() {
        if (engine == null || roundOver) return;

        engine.playerHit(human);
        renderAll(shouldHideDealerHoleCard());

        if (human.getState() != PlayerState.PLAYING) {
            if (human.getState() == PlayerState.BUSTED) {
                view.setStatusText("You busted!");
            } else {
                view.setStatusText("21! Standing automatically.");
            }
            engine.advanceTurn();
            playRestOfRound();
        }
    }

    private void onStand() {
        if (engine == null || roundOver) return;

        engine.playerStand(human);
        engine.advanceTurn();

        renderAll(shouldHideDealerHoleCard());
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
            }
        }
    }

    private void onSave() {
        if (engine == null) return;

        BlackjackSaveManager manager = new BlackjackSaveManager(engine);

        // take string and cipher it
        String rawSave = manager.saveToString();
        String encryptedSave = EncryptionUtils.encrypt(rawSave);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Save Game");
        alert.setHeaderText("Copy this string to load the game later:");

        TextArea ta = new TextArea(encryptedSave);
        ta.setEditable(false);
        ta.setWrapText(false);
        ta.setPrefRowCount(8);
        ta.setPrefColumnCount(60);

        alert.getDialogPane().setContent(ta);
        alert.showAndWait();
    }

    private void playRestOfRound() {
        view.setHitStandEnabled(false);

        moneyBeforeSettlement.clear();

        for (Player p : engine.getPlayers()) {
            if (p instanceof Bettable b) {
                moneyBeforeSettlement.put(p, b.getMoney() + b.getCurrentBet());
            }
        }

        playAutomatedTurn(bot1, () ->
                playAutomatedTurn(bot2, () ->
                        playAutomatedTurn(dealer, () -> {
                            engine.settleRound();
                            endRound(buildResultMessage());
                        })
                )
        );
    }

    private void playAutomatedTurn(Player player, Runnable afterTurn) {
        view.setTurnText(player.getName() + "'s turn");
        renderAll(shouldHideDealerHoleCard(), player);

        PauseTransition pause = new PauseTransition(Duration.seconds(0.8));

        pause.setOnFinished(e -> {
            if (player.getState() == PlayerState.PLAYING && shouldAutoHit(player)) {
                engine.playerHit(player);
                renderAll(shouldHideDealerHoleCard(), player);

                if (player.getState() != PlayerState.PLAYING) {
                    engine.advanceTurn();

                    PauseTransition nextPause = new PauseTransition(Duration.seconds(0.8));
                    nextPause.setOnFinished(ev -> afterTurn.run());
                    nextPause.play();
                } else {
                    playAutomatedTurn(player, afterTurn);
                }
            } else {
                if (player.getState() == PlayerState.PLAYING) {
                    engine.playerStand(player);
                }

                engine.advanceTurn();
                renderAll(shouldHideDealerHoleCard(), player);

                PauseTransition nextPause = new PauseTransition(Duration.seconds(0.8));
                nextPause.setOnFinished(ev -> afterTurn.run());
                nextPause.play();
            }
        });

        pause.play();
    }

    private boolean shouldAutoHit(Player p) {
        if (p instanceof ComputerPlayer cp) return cp.shouldHit();
        if (p instanceof Dealer d) return d.shouldHit();
        return false;
    }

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
        renderAll(hideDealerHoleCard, current);
    }

    private void renderAll(boolean hideDealerHoleCard, Player highlightedPlayer) {
        List<Player> centerRow = new ArrayList<>();

        if (bot1 != null) centerRow.add(bot1);
        if (human != null) centerRow.add(human);
        if (bot2 != null) centerRow.add(bot2);

        view.renderPlayers(centerRow, highlightedPlayer);

        if (dealer != null) {
            view.updateDealer(dealer, hideDealerHoleCard, dealer == highlightedPlayer);
        }
    }

    private boolean shouldHideDealerHoleCard() {
        Player current = safeCurrentPlayer();

        if (roundOver || engine.isRoundOver()) return false;
        if (current == dealer) return false;

        return true;
    }

    private Player safeCurrentPlayer() {
        try {
            return engine.getCurrentPlayer();
        } catch (Exception e) {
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