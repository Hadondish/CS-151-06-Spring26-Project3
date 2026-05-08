package cs151.project3.blackjack.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PlayerHandValueTest {

    @Test
    void handValueAddsCardsCorrectly() {
        HumanPlayer player = new HumanPlayer("Test");

        player.addCard(new Card(Suit.HEARTS, Rank.TEN));
        player.addCard(new Card(Suit.CLUBS, Rank.SEVEN));

        assertEquals(17, player.getHandValue());
    }

    @Test
    void aceCountsAsElevenWhenSafe() {
        HumanPlayer player = new HumanPlayer("Test");

        player.addCard(new Card(Suit.HEARTS, Rank.ACE));
        player.addCard(new Card(Suit.CLUBS, Rank.NINE));

        assertEquals(20, player.getHandValue());
    }

    @Test
    void aceConvertsToOneToAvoidBust() {
        HumanPlayer player = new HumanPlayer("Test");

        player.addCard(new Card(Suit.HEARTS, Rank.ACE));
        player.addCard(new Card(Suit.CLUBS, Rank.NINE));
        player.addCard(new Card(Suit.SPADES, Rank.FIVE));

        assertEquals(15, player.getHandValue());
    }

    @Test
    void multipleAcesAreHandledCorrectly() {
        HumanPlayer player = new HumanPlayer("Test");

        player.addCard(new Card(Suit.HEARTS, Rank.ACE));
        player.addCard(new Card(Suit.CLUBS, Rank.ACE));
        player.addCard(new Card(Suit.SPADES, Rank.NINE));

        assertEquals(21, player.getHandValue());
    }
}