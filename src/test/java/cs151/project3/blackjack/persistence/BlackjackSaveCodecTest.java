package cs151.project3.blackjack.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import cs151.project3.blackjack.logic.BlackjackEngine;
import cs151.project3.blackjack.model.Bettable;
import cs151.project3.blackjack.model.Card;
import cs151.project3.blackjack.model.Dealer;
import cs151.project3.blackjack.model.HumanPlayer;
import cs151.project3.blackjack.model.Player;
import cs151.project3.blackjack.model.PlayerState;
import cs151.project3.blackjack.model.Rank;
import cs151.project3.blackjack.model.Suit;

class BlackjackSaveCodecTest {

    @Test
    void encodeProducesNonEmptySaveString() {
        BlackjackEngine engine = new BlackjackEngine();
        engine.addDefaultPlayers();
        engine.startRound();

        BlackjackSaveCodec codec = new BlackjackSaveCodec();
        String save = codec.encode(engine);

        assertNotNull(save);
        assertFalse(save.isBlank());
        assertTrue(save.contains("CURRENT="));
        assertTrue(save.contains("DECK="));
        assertTrue(save.contains("PLAYER="));
    }

    @Test
    void decodeRestoresPlayerCountAndCurrentIndex() {
        BlackjackEngine engine = new BlackjackEngine();
        engine.addDefaultPlayers();
        engine.startRound();
        engine.advanceTurn();

        BlackjackSaveCodec codec = new BlackjackSaveCodec();
        String save = codec.encode(engine);

        DecodedBlackjackState decoded = codec.decode(save);

        assertEquals(engine.getPlayers().size(), decoded.getPlayers().size());
        assertEquals(engine.getCurrentPlayerIndex(), decoded.getCurrentPlayerIndex());
    }

    @Test
    void decodeRestoresCardsAndStates() {
        BlackjackEngine engine = new BlackjackEngine();

        HumanPlayer human = new HumanPlayer("You", 1000);
        human.placeBet(100);
        human.addCard(new Card(Suit.HEARTS, Rank.ACE));
        human.addCard(new Card(Suit.SPADES, Rank.KING));
        human.setState(PlayerState.BLACKJACK);

        Dealer dealer = new Dealer();
        dealer.addCard(new Card(Suit.CLUBS, Rank.TEN));
        dealer.addCard(new Card(Suit.DIAMONDS, Rank.SEVEN));
        dealer.setState(PlayerState.STANDING);

        engine.setPlayers(java.util.List.of(human, dealer));
        engine.setDeck(java.util.List.of(new Card(Suit.CLUBS, Rank.TWO)));
        engine.setCurrentPlayerIndex(0);

        BlackjackSaveCodec codec = new BlackjackSaveCodec();
        DecodedBlackjackState decoded = codec.decode(codec.encode(engine));

        Player decodedHuman = decoded.getPlayers().get(0);

        assertInstanceOf(HumanPlayer.class, decodedHuman);
        assertEquals("You", decodedHuman.getName());
        assertEquals(PlayerState.BLACKJACK, decodedHuman.getState());
        assertEquals(2, decodedHuman.getHand().size());

        Bettable bettable = (Bettable) decodedHuman;
        assertEquals(900, bettable.getMoney());
        assertEquals(100, bettable.getCurrentBet());
    }

    @Test
    void badSaveStringThrows() {
        BlackjackSaveCodec codec = new BlackjackSaveCodec();

        assertThrows(IllegalArgumentException.class, () -> codec.decode(""));
        assertThrows(IllegalArgumentException.class, () -> codec.decode("BAD_DATA"));
    }
}