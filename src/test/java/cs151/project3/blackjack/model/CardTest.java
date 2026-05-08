package cs151.project3.blackjack.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class CardTest {

    @Test
    void cardStoresSuitAndRank() {
        Card card = new Card(Suit.HEARTS, Rank.ACE);

        assertEquals(Suit.HEARTS, card.getSuit());
        assertEquals(Rank.ACE, card.getRank());
    }

    @Test
    void cardValuesAreCorrect() {
        assertEquals(2, new Card(Suit.CLUBS, Rank.TWO).getValue());
        assertEquals(10, new Card(Suit.CLUBS, Rank.KING).getValue());
        assertEquals(11, new Card(Suit.CLUBS, Rank.ACE).getValue());
    }
}