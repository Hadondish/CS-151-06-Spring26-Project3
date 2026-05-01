package cs151.project3.blackjack.model;

public interface Bettable {
    int getMoney();
    int getCurrentBet();
    void setMoney(int money);
    void setCurrentBet(int currentBet);
    void placeBet(int amount);
    void winBet();
    void loseBet();
    void pushBet();
}
