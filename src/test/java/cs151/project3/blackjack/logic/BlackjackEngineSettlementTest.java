package cs151.project3.blackjack.logic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import cs151.project3.blackjack.model.Card;
import cs151.project3.blackjack.model.Dealer;
import cs151.project3.blackjack.model.HumanPlayer;
import cs151.project3.blackjack.model.PlayerState;
import cs151.project3.blackjack.model.Rank;
import cs151.project3.blackjack.model.Suit;

class BlackjackEngineSettlementTest {

    @Test
    void playerBustLosesBet() {
        BlackjackEngine engine = new BlackjackEngine();

        HumanPlayer human = new HumanPlayer("You", 1000);
        Dealer dealer = new Dealer();

        human.placeBet(100);
        human.setState(PlayerState.BUSTED);

        dealer.addCard(new Card(Suit.HEARTS, Rank.TEN));
        dealer.addCard(new Card(Suit.CLUBS, Rank.SEVEN));
        dealer.setState(PlayerState.STANDING);

        engine.setPlayers(java.util.List.of(human, dealer));

        engine.settleRound();

        assertEquals(900, human.getMoney());
        assertEquals(0, human.getCurrentBet());
    }

    @Test
    void dealerBustPaysPlayer() {
        BlackjackEngine engine = new BlackjackEngine();

        HumanPlayer human = new HumanPlayer("You", 1000);
        Dealer dealer = new Dealer();

        human.placeBet(100);
        human.addCard(new Card(Suit.HEARTS, Rank.TEN));
        human.addCard(new Card(Suit.CLUBS, Rank.NINE));
        human.setState(PlayerState.STANDING);

        dealer.addCard(new Card(Suit.HEARTS, Rank.KING));
        dealer.addCard(new Card(Suit.CLUBS, Rank.QUEEN));
        dealer.addCard(new Card(Suit.SPADES, Rank.FIVE));
        dealer.setState(PlayerState.BUSTED);

        engine.setPlayers(java.util.List.of(human, dealer));

        engine.settleRound();

        assertEquals(1100, human.getMoney());
    }

    @Test
    void equalHandsPush() {
        BlackjackEngine engine = new BlackjackEngine();

        HumanPlayer human = new HumanPlayer("You", 1000);
        Dealer dealer = new Dealer();

        human.placeBet(100);
        human.addCard(new Card(Suit.HEARTS, Rank.TEN));
        human.addCard(new Card(Suit.CLUBS, Rank.EIGHT));
        human.setState(PlayerState.STANDING);

        dealer.addCard(new Card(Suit.SPADES, Rank.TEN));
        dealer.addCard(new Card(Suit.DIAMONDS, Rank.EIGHT));
        dealer.setState(PlayerState.STANDING);

        engine.setPlayers(java.util.List.of(human, dealer));

        engine.settleRound();

        assertEquals(1000, human.getMoney());
    }

    @Test
    void playerBlackjackBeatsNormalDealer() {
        BlackjackEngine engine = new BlackjackEngine();

        HumanPlayer human = new HumanPlayer("You", 1000);
        Dealer dealer = new Dealer();

        human.placeBet(100);
        human.addCard(new Card(Suit.HEARTS, Rank.ACE));
        human.addCard(new Card(Suit.CLUBS, Rank.KING));
        human.setState(PlayerState.BLACKJACK);

        dealer.addCard(new Card(Suit.SPADES, Rank.TEN));
        dealer.addCard(new Card(Suit.DIAMONDS, Rank.NINE));
        dealer.setState(PlayerState.STANDING);

        engine.setPlayers(java.util.List.of(human, dealer));

        engine.settleRound();

        assertEquals(1100, human.getMoney());
    }
}