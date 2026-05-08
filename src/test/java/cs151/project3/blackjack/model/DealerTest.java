package cs151.project3.blackjack.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import org.junit.jupiter.api.Test;

class DealerTest {

    @Test
    void dealerStandsOnSeventeen() {
        Dealer dealer = new Dealer();

        dealer.addCard(new Card(Suit.HEARTS, Rank.TEN));
        dealer.addCard(new Card(Suit.CLUBS, Rank.SEVEN));

        assertFalse(dealer.shouldHit());
    }

    @Test
    void dealerStandsAboveSeventeen() {
        Dealer dealer = new Dealer();

        dealer.addCard(new Card(Suit.HEARTS, Rank.TEN));
        dealer.addCard(new Card(Suit.CLUBS, Rank.EIGHT));

        assertFalse(dealer.shouldHit());
    }
}