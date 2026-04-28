package cs151.project3.blackjack.model;

public interface Bettable {
    int getMoney();
    int getCurrentBet();
    void placeBet(int amount);
    void winBet();
    void loseBet();
    void pushBet();
}
