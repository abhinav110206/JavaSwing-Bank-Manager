/**
 * BankAccount.java
 * Represents a single bank account and handles deposit/withdrawal logic.
 */
public class BankAccount {
    private String accountNumber;
    private double balance;
    private String accountHolder;

    // Constructor
    public BankAccount(String accountNumber, String accountHolder, double initialBalance) {
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder;
        // Ensure initial balance is not negative
        this.balance = Math.max(0, initialBalance);
    }

    /**
     * Deposits the specified amount into the account.
     * @param amount The amount to deposit.
     * @return true if the deposit was successful, false otherwise.
     */
    public boolean deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            return true;
        }
        return false;
    }

    /**
     * Withdraws the specified amount from the account.
     * @param amount The amount to withdraw.
     * @return true if the withdrawal was successful, false otherwise (e.g., insufficient funds).
     */
    public boolean withdraw(double amount) {
        // Check for positive amount and sufficient funds
        if (amount > 0 && amount <= balance) {
            balance -= amount;
            return true;
        }
        return false;
    }

    // --- Getters ---

    public double getBalance() {
        return balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
    
    public String getAccountHolder() {
        return accountHolder;
    }
    
    // Formatting helper
    public String getFormattedBalance() {
        return String.format("$%.2f", balance);
    }
}