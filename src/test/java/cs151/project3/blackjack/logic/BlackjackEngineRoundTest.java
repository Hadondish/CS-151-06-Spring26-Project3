package cs151.project3.blackjack.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import cs151.project3.blackjack.model.ComputerPlayer;
import cs151.project3.blackjack.model.Dealer;
import cs151.project3.blackjack.model.HumanPlayer;
import cs151.project3.blackjack.model.Player;

class BlackjackEngineRoundTest {

    @Test
    void defaultPlayersCreatesFourPlayers() {
        BlackjackEngine engine = new BlackjackEngine();

        engine.addDefaultPlayers();

        assertEquals(4, engine.getPlayers().size());
        assertInstanceOf(HumanPlayer.class, engine.getPlayers().get(0));
        assertInstanceOf(ComputerPlayer.class, engine.getPlayers().get(1));
        assertInstanceOf(ComputerPlayer.class, engine.getPlayers().get(2));
        assertInstanceOf(Dealer.class, engine.getPlayers().get(3));
    }

    @Test
    void startRoundDealsTwoCardsToEachPlayer() {
        BlackjackEngine engine = new BlackjackEngine();
        engine.addDefaultPlayers();

        engine.startRound();

        for (Player player : engine.getPlayers()) {
            assertEquals(2, player.getHand().size());
        }

        assertEquals(44, engine.getDeck().size());
    }

    @Test
    void startRoundRequiresPlayers() {
        BlackjackEngine engine = new BlackjackEngine();

        assertThrows(IllegalStateException.class, engine::startRound);
    }
}