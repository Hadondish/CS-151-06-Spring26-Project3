package cs151.project3.blackjack.persistence;

import cs151.project3.blackjack.logic.BlackjackEngine;

public class BlackjackSaveManager {

    private final BlackjackEngine engine;
    private final BlackjackSaveCodec codec;

    public BlackjackSaveManager(BlackjackEngine engine) {
        this.engine = engine;
        this.codec = new BlackjackSaveCodec();
    }

    public String saveToString() {
        return codec.encode(engine);
    }

    public void loadFromString(String saveString) {
        DecodedBlackjackState state = codec.decode(saveString);

        engine.setPlayers(state.getPlayers());
        engine.setDeck(state.getDeck());
        engine.setCurrentPlayerIndex(state.getCurrentPlayerIndex());
    }
}