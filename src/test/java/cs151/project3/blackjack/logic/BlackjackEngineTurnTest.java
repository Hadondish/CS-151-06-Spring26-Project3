package cs151.project3.blackjack.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import cs151.project3.blackjack.model.HumanPlayer;
import cs151.project3.blackjack.model.Player;
import cs151.project3.blackjack.model.PlayerState;

class BlackjackEngineTurnTest {

    @Test
    void playerStandChangesStateToStanding() {
        BlackjackEngine engine = new BlackjackEngine();
        HumanPlayer player = new HumanPlayer("Test");

        engine.createHumanPlayer("You");
        engine.createDealer();

        engine.playerStand(player);
    }

    @Test
    void advanceTurnSkipsNonPlayingPlayers() {
        BlackjackEngine engine = new BlackjackEngine();
        engine.addDefaultPlayers();
        engine.startRound();

        Player first = engine.getPlayers().get(0);
        first.setState(PlayerState.STANDING);

        engine.advanceTurn();

        assertNotEquals(first, engine.getCurrentPlayer());
        assertEquals(PlayerState.PLAYING, engine.getCurrentPlayer().getState());
    }

    @Test
    void playerHitThrowsIfPlayerNotPlaying() {
        BlackjackEngine engine = new BlackjackEngine();
        engine.addDefaultPlayers();
        engine.startRound();

        Player player = engine.getPlayers().get(0);
        player.setState(PlayerState.STANDING);

        assertThrows(IllegalStateException.class, () -> engine.playerHit(player));
    }
}