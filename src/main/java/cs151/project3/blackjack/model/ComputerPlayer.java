package cs151.project3.blackjack.model;


public class ComputerPlayer extends Player implements Bettable {

    private int money;
    private int currentBet;

     public ComputerPlayer(String name, int startingMoney, int currentBet) {
        super(name);
        this.money = startingMoney;
        this.currentBet = currentBet;
    }

    public ComputerPlayer(String name) {
        super(name);
        this.money = 1000; // Default starting money
        this.currentBet = 0;
    }

    public boolean shouldHit() {
        int value = getHandValue();

        if (value <= 11) return true;     // always hit
        if (value >= 18) return false;    // always stand

        // middle zone: 12–17 → randomness
        double rand = Math.random();

        if (value <= 13) {
            return rand < 0.8; // mostly hit
        } else if (value <= 15) {
            return rand < 0.6;
        } else { // 16–17
            return rand < 0.4; // more cautious
        }
    }

    @Override
    public int getMoney() {
        return money;
    }

    @Override
    public void setMoney(int money) {
        if (money < 0) {
            throw new IllegalArgumentException("Money cannot be negative");
        }
        this.money = money;
    }

    @Override
    public int getCurrentBet() {
        return currentBet;
    }

    @Override
    public void setCurrentBet(int bet) {
        if (bet < 0 || bet > money) {
            throw new IllegalArgumentException("Invalid bet amount");
        }
        
        this.currentBet = bet;
    }
    
    @Override
    public void placeBet(int amount) {
        if (amount > money || amount <= 0) {
            throw new IllegalArgumentException("Invalid bet amount");
        }

        currentBet = amount;
        money -= amount; 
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