package main;

import java.util.ArrayList;
import java.util.List;
import java.time.YearMonth;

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
    private String accountName = "My Account";
    private double balanceThreshold;
    private boolean thresholdEnabled = false;
    private static final double monthlyInterestRate = 0.0025;
    private YearMonth lastInterestMonth = YearMonth.now();

    public BankAccount() {
        this(100000);
    }

    public BankAccount(int accountID) {
        this.balance = 0;
        this.isOpen = true;
        this.accountID = accountID;
        this.loanBalance = 0;
        this.isFrozen = false;
    }

    public void deposit(double amount) {
        this.requireNotFrozen();
        this.checkIfAccountOpen();

        if (amount > 0) {
            this.balance += amount;
            transactionHistory.add("Deposit: $" + amount);
        } else {
            throw new IllegalArgumentException();
        }

    }

    public boolean withdraw(double amount) {
        this.requireNotFrozen();
        this.checkIfAccountOpen();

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

    public void closeAccount() {
        this.requireNotFrozen();
        this.checkIfAccountOpen();

        checkLoanPaid();

        if (this.balance > 0 && !this.withdraw(this.balance)) {
            throw new IllegalStateException("Cannot withdraw remaining balance");
        }

        if (this.balance < 0) {
            throw new IllegalStateException("Cannot close account with a negative balance.");
        }

        this.isOpen = false;
    }

    public void transfer(BankAccount otherAccount, double amount) {
        if (otherAccount == null) {
            throw new IllegalArgumentException();
        }

        if (this == otherAccount) {
            throw new IllegalArgumentException();
        }

        this.requireNotFrozen();
        otherAccount.requireNotFrozen();
        this.checkIfAccountOpen();
        otherAccount.checkIfAccountOpen();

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

    public void loan(double amount) {
        this.requireNotFrozen();
        this.checkIfAccountOpen();

        if (amount <= 0) {
            throw new IllegalArgumentException();
        }

        this.balance += amount;
        this.loanBalance += amount;
    }

    public void payBackLoan(double amount) {
        this.requireNotFrozen();
        this.checkIfAccountOpen();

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

    public void setBalanceThreshold(double threshold) {
        this.checkIfAccountOpen();

        if (threshold < 0 || !Double.isFinite(threshold)) {
            throw new IllegalArgumentException("Invalid balance threshold");
        }

        this.balanceThreshold = threshold;
        this.thresholdEnabled = true;
    }

    public void freezeAccount() {
        this.requireNotFrozen();
        this.checkIfAccountOpen();

        this.isFrozen = true;
    }

    public void unfreezeAccount() {
        if (!this.isFrozen) {
            throw new IllegalStateException("Account is not frozen");
        }

        this.isFrozen = false;

    }

    public boolean isOverdraft(double amount) {
        return amount > this.balance;
    }

    public boolean shouldWarnLowBalance(double previousBalance) {
        return this.thresholdEnabled
            && previousBalance >= this.balanceThreshold
            && this.balance < this.balanceThreshold;
    }

    public double applyMonthlyInterest(YearMonth currentMonth) {
        if (!this.isOpen || !this.accountType.equals("Savings")) {
            return 0;
        }
        if (!currentMonth.isAfter(this.lastInterestMonth) || this.balance <= 0) {
            return 0;
        }

        double interest = this.balance * monthlyInterestRate;
        interest = Math.round(interest * 100) / 100.0;

        this.balance += interest;
        this.lastInterestMonth = currentMonth;
        transactionHistory.add("Monthly Interest: $" + interest);

        return interest; 
    }

    public int getAccountID() {
        return this.accountID;
    }

    public boolean isAccountOpen() {
        return this.isOpen;
    }

    public void setAccountID(int newAccountID) {
        this.accountID = newAccountID;
    }

    public double getRemainingDailyLimit() {
        return dailyLimit - this.totalWithdrawnToday;
    }

    public List<String> getTransactionHistory() {
        return new ArrayList<>(transactionHistory);
    }

    public double getOverdraftFee() {
        return overdraftFee;
    }

    public String getAccountType() {
        return this.accountType;
    }

    public boolean getFrozenStatus() {
        return this.isFrozen;
    }

    public double getBalance() {
        return this.balance;
    }

    public double getLoanBalance() {
        return this.loanBalance;
    }

    public void setAccountType(String newAccountType) {
        this.accountType = newAccountType;
    }
    public String getAccountName() {
        return this.accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public double getBalanceThreshold() {
        return this.balanceThreshold; 
    }

    private void checkIfAccountOpen() {
        if (!this.isOpen) {
            throw new IllegalStateException("Account is closed");
        }
    }

    private void checkLoanPaid() {
        if (this.loanBalance > 0) {
            if (this.balance >= this.loanBalance) {
                this.payBackLoan(this.loanBalance);
            } else {
                throw new IllegalStateException("Cannot close account with unpaid loan");
            }
        }
    }

    private void requireNotFrozen() {
        if (this.isFrozen) {
            throw new IllegalStateException("Account is frozen");
        }
    }

    private void chargeOverdraftFee() {
        this.balance -= overdraftFee;
        transactionHistory.add("Overdraft Fee: $" + overdraftFee);
    }



}
