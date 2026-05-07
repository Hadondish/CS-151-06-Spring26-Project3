package cs151.project3.persistence;
// Score Entry will organize user account data, for high scores, and encryption
public class ScoreEntry {
    
    private final String username;
    private final int score;

    public ScoreEntry(String username, int score) {
        this.username = username;
        this.score = score;
    }

    public String getUsername() {
        return username;
    }

    public int getScore() {
        return score;
    }
}