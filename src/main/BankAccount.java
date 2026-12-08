package main;

import java.util.ArrayList;
import java.util.List;

public class BankAccount {

    private double balance;
    private int accountID;
    private ArrayList<String> transactionHistory = new ArrayList<>();
    private boolean isOpen;
    private double dailyLimit = 1000;
    private double totalWithdrawnToday;
    private double loanBalance;
    private boolean isFrozen;
    private static double overdraftFee = 35.0;
    private String accountType = "Checking";


    public BankAccount() {
        this(100000);
    }
    public BankAccount(int accountID){
        this.balance = 0;
        this.isOpen = true;
        this.accountID = accountID;
        this.loanBalance = 0;
        this.isFrozen = false;
    }

    public void deposit(double amount) {
        this.requireNotFrozen();
        if (this.isOpen) {
            if (amount > 0) {
                this.balance += amount;
                transactionHistory.add("Deposit: $" + amount);
            } else {
                throw new IllegalArgumentException();
            }
        } else {
            throw new IllegalStateException();
        }
    }

    public double getBalance() {
        return this.balance;
    }

    public boolean withdraw(double amount) {
        this.requireNotFrozen();
        if (!this.isOpen) {
            throw new IllegalStateException();
        }
        if (amount <= 0) {
            return false;
        }
        if (this.totalWithdrawnToday + amount > dailyLimit) {
            return false;
        }

        boolean overdraft = isOverdraft(amount);

        this.balance -= amount;
        this.totalWithdrawnToday += amount;
        transactionHistory.add("Withdrawal: $" + amount);

        if (overdraft) {
            chargeOverdraftFee();
        }

        return true;
    }

    public double getRemainingDailyLimit() {
        return dailyLimit - this.totalWithdrawnToday;
    }

    public List<String> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public void closeAccount() {
        this.requireNotFrozen();

        if (!this.isOpen) {
            throw new IllegalStateException();
        }

        if (this.loanBalance > 0) {
            if (this.balance >= this.loanBalance) {
                this.payBackLoan(this.loanBalance);
            } else {
                throw new IllegalStateException("Cannot close account with unpaid loan");
            }
        }

        if (this.balance > 0 && !this.withdraw(this.balance)) {
            throw new IllegalStateException("Cannot withdraw remaining balance");
        }

        if (this.balance < 0) {
            throw new IllegalStateException("Cannot close account with a negative balance.");
        }

        this.isOpen = false;
    }

    public boolean isAccountOpen() {
        return this.isOpen;
    }

    public void transfer(BankAccount otherAccount, double amount) {
        if (otherAccount == null){
            throw new IllegalArgumentException();
        }  
        
        this.requireNotFrozen();
        otherAccount.requireNotFrozen();
      
        if (this == otherAccount) {
            throw new IllegalArgumentException();
        }
        if (!this.isOpen || !otherAccount.isOpen) {
            throw new IllegalStateException();
        }
        if (!(amount > 0) || amount > this.balance) {
            throw new IllegalArgumentException();
        }

        this.balance -= amount;
        otherAccount.balance += amount;

        transactionHistory.add("Transfer to Account " 
            + otherAccount.getAccountID() + ": $" + amount);
        
        otherAccount.transactionHistory.add("Transfer from Account " 
            + this.getAccountID() + ": $" + amount);
    }

    public int getAccountID() {
        return this.accountID;
    }
    public void setAccountID(int newAccountID){
        this.accountID = newAccountID;
    }

    public void loan(double amount) {
        this.requireNotFrozen();

        if (!this.isOpen) {
            throw new IllegalStateException();
        }
        if (amount <= 0) {
            throw new IllegalArgumentException();
        }

        this.balance += amount;
        this.loanBalance += amount;
    }

    public void payBackLoan(double amount) {
        this.requireNotFrozen();

        if (!this.isOpen) {
            throw new IllegalStateException("Account is closed");
        }
        if (!(amount > 0)) {
            throw new IllegalArgumentException("Payment must be positive");
        }
        if (amount > this.loanBalance) {
            throw new IllegalArgumentException("Payment exceeds loan balance");
        }
        if (amount > this.balance) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        this.balance -= amount;
        this.loanBalance -= amount;
    }

    public double getLoanBalance() {
        return this.loanBalance;
    }

    public void freezeAccount() {
        this.requireNotFrozen();

        if (!this.isOpen) {
            throw new IllegalStateException("Account is closed");
        }

        this.isFrozen = true;
    }

    public boolean getFrozenStatus(){
        return this.isFrozen;
    }

    private void requireNotFrozen() {
        if (this.isFrozen) {
            throw new IllegalStateException("Account is frozen");
        }
    }

    public boolean isOverdraft(double amount){
        return amount > this.balance;
    }

    private void chargeOverdraftFee(){
        this.balance -= overdraftFee;
        transactionHistory.add("Overdraft Fee: $" + overdraftFee);
    }

    public double getOverdraftFee(){
        return overdraftFee;
    }

    public String getAccountType(){
        return this.accountType;
    }

    public void setAccountType(String newAccountType){
        this.accountType = newAccountType;
    }
    
}
