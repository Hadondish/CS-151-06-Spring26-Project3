package cs151.project3.blackjack.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

class HumanPlayerBetTest {

    @Test
    void placeBetSubtractsMoneyAndStoresBet() {
        HumanPlayer player = new HumanPlayer("Test", 1000);

        player.placeBet(100);

        assertEquals(900, player.getMoney());
        assertEquals(100, player.getCurrentBet());
    }

    @Test
    void cannotBetMoreThanMoney() {
        HumanPlayer player = new HumanPlayer("Test", 100);

        assertThrows(IllegalArgumentException.class, () -> player.placeBet(200));
    }

    @Test
    void cannotBetZeroOrNegative() {
        HumanPlayer player = new HumanPlayer("Test", 100);

        assertThrows(IllegalArgumentException.class, () -> player.placeBet(0));
        assertThrows(IllegalArgumentException.class, () -> player.placeBet(-10));
    }

    @Test
    void winBetPaysOriginalBetAndWinnings() {
        HumanPlayer player = new HumanPlayer("Test", 1000);

        player.placeBet(100);
        player.winBet();

        assertEquals(1100, player.getMoney());
        assertEquals(0, player.getCurrentBet());
    }

    @Test
    void loseBetClearsCurrentBet() {
        HumanPlayer player = new HumanPlayer("Test", 1000);

        player.placeBet(100);
        player.loseBet();

        assertEquals(900, player.getMoney());
        assertEquals(0, player.getCurrentBet());
    }

    @Test
    void pushBetReturnsBet() {
        HumanPlayer player = new HumanPlayer("Test", 1000);

        player.placeBet(100);
        player.pushBet();

        assertEquals(1000, player.getMoney());
        assertEquals(0, player.getCurrentBet());
    }
}