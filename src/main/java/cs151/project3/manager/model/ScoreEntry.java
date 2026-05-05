package cs151.project3.manager.model;

// one row in the high scores file: who, which game, what score
public class ScoreEntry {

    public static final String GAME_BLACKJACK = "BLACKJACK";
    public static final String GAME_SNAKE = "SNAKE";

    private final String username;
    private final String game;
    private final int score;

    public ScoreEntry(String username, String game, int score) {
        this.username = username;
        this.game = game;
        this.score = score;
    }

    public String getUsername() {
        return username;
    }

    public String getGame() {
        return game;
    }

    public int getScore() {
        return score;
    }
}