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

    public int getMoney() {
        return money;
    }

    public int getCurrentBet() {
        return currentBet;
    }
    
    public void placeBet(int amount) {
        if (amount > money) {
            throw new IllegalArgumentException("Not enough money");
        }
        currentBet = amount;
    }

    public void winBet() {
        money += currentBet;
        currentBet = 0;
    }

    public void loseBet() {
        money -= currentBet;
        currentBet = 0;
    }
}