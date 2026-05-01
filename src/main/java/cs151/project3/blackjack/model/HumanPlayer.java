package cs151.project3.blackjack.model;

public class HumanPlayer extends Player implements Bettable {

    private int money;
    private int currentBet;

    public HumanPlayer(String name, int startingMoney) {
        super(name);
        this.money = startingMoney;
    }

    public HumanPlayer(String name) {
        super(name);
        this.money = 1000; // Default starting money
        this.currentBet = 0;
    }

    @Override
    public int getMoney() {
        return money;
    }

    @Override
    public int getCurrentBet() {
        return currentBet;
    }
    
    @Override
    public void placeBet(int amount) {
        if (amount > money || amount <= 0) {
            throw new IllegalArgumentException("Invalid bet amount");
        }

        currentBet = amount;
        money -= amount; // 
    }

    @Override
    public void winBet() {
        money += currentBet * 2; // original bet + winnings
        currentBet = 0;
    }

    @Override
    public void loseBet() {
        currentBet = 0;
    }

    @Override
    public void pushBet() {
        money += currentBet; // refund bet
        currentBet = 0;
    }
}