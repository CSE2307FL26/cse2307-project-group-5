package main;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.time.YearMonth;

public class MainMenu {

    private static final int EXIT_SELECTION = 15;
    private static final int MAX_SELECTION = 15;

    private BankAccount userAccount;
    private ArrayList<BankAccount> accounts;
    private Scanner keyboardInput;
    private Bank bank;

    public MainMenu() {
        this.bank = new Bank();
        this.userAccount = bank.createBankAccount();
        this.keyboardInput = new Scanner(System.in);
        this.accounts = new ArrayList<>();
        this.accounts.add(userAccount);
    }

    public void displayOptions() {
        System.out.println("Welcome to the 2037 Bank App!");

        System.out.println("1. Make a deposit");

        System.out.println("2. Make a withdrawal");

        System.out.println("3. View account balances");

        System.out.println("4. View Transaction History");

        System.out.println("5. Create a new account");

        System.out.println("6. Rename an account");

        System.out.println("7. Transfer money to another customer");

        System.out.println("8. Freeze an account");

        System.out.println("9. Unfreeze an account");

        System.out.println("10. Take out a loan");

        System.out.println("11. Pay back a loan");

        System.out.println("12. View loan balance");

        System.out.println("13. Close an account");

        System.out.println("14. Set a low balance threshold");

        System.out.println("15. Exit the app");

    }

    public int getUserSelection(int max) {
        int selection = -1;
        while (selection < 1 || selection > max) {
            System.out.print("Please make a selection: ");
            selection = keyboardInput.nextInt();
        }
        return selection;
    }

    public void processInput(int selection) {
        switch (selection) {
            case 1:
                performDeposit();
                break;
            case 2:
                performWithdrawal();
                break;
            case 3:
                performViewAccountBalances();
                break;
            case 4:
                viewTransactionHistory();
                break;
            case 5:
                performCreateNewAccount();
                break;
            case 6:
                performRenameAccount();
                break;
            case 7:
                performTransfer();
                break;
            case 8:
                performFreezeAccount();
                break;
            case 9:
                performUnfreezeAccount();
                break;
            case 10:
                performLoan();
                break;
            case 11:
                performPayBackLoan();
                break;
            case 12:
                performViewLoanBalance();
                break;
            case 13:
                performCloseAccount();
                break;
            case 14: 
                performSetBalanceThreshold();
                break;
            case 15:
                break;
        }
    }

    public void performDeposit() {
        BankAccount accountSelected = selectAccount("deposit into");

        if (!canUseAccount(accountSelected, "Depositing")) {
            return;
        }

        double depositAmount = readPositiveAmount("How much would you like to deposit: ", "Deposit");
        if (depositAmount < 0) {
            return;
        }

        accountSelected.deposit(depositAmount);
        System.out.println("Deposit successful!");
        System.out.println("Your balance is: $" + accountSelected.getBalance());
    }

    public void performWithdrawal() {
        BankAccount accountSelected = selectAccount("withdraw from");
        if (!canUseAccount(accountSelected, "Withdrawal")) {
            return;
        }

        double withdrawalAmount = readPositiveAmount("How much would you like to withdraw: ", "Withdrawal");
        if (withdrawalAmount < 0) {
            return;
        }

        double previousBalance = accountSelected.getBalance();
        boolean overdraft = accountSelected.isOverdraft(withdrawalAmount);
        if (!accountSelected.withdraw(withdrawalAmount)) {
            displayWithdrawalFailure(accountSelected);
            return;
        }
        displayWithdrawalSuccess(accountSelected, overdraft);
        displayBalanceWarning(accountSelected, previousBalance);
    }

    public void performViewAccountBalances() {
        if (getNumOfAccounts() == 0) {
            System.out.println("You do not currently have any accounts with us.");
            return;
        }
        BankAccount accountSelected = selectAccount("access");

        if (accountSelected == null) {
            return;
        }

        System.out.println("Balance for account: "
                + accountSelected.getAccountName() + ": $" + accountSelected.getBalance());
    }

    public void performCreateNewAccount() {
        int choice = askAccountType();

        if (choice != 1 && choice != 2) {
            System.out.println("Please pick a valid option");
            return;
        }

        createAccount();
        BankAccount newAccount = accounts.get(accounts.size() - 1);

        if (choice == 1) {
            newAccount.setAccountType("Checking");
        } else {
            newAccount.setAccountType("Savings");
        }

        nameAccount(newAccount);
        System.out.println("Your new " + newAccount.getAccountType() + " account has been created: '" + newAccount.getAccountName() + "' Thank you for creating an account with us!");
    }

    public void performRenameAccount(){
        if (getNumOfAccounts() == 0) {
            System.out.println("You do not currently have any accounts with us.");
            return;
        }

        BankAccount accountSelected = selectAccount("rename");
        
        if (accountSelected == null) {
            return;
        }

        System.out.println("Current name: " + accountSelected.getAccountName());
        nameAccount(accountSelected);
        System.out.println("Changed name: " + accountSelected.getAccountName());

    }

    public void performSetBalanceThreshold() {
        BankAccount accountSelected = selectAccount("set a balance threshold for");
        if (!canUseAccount(accountSelected, "Setting a balance threshold")) {
            return;
        }
        System.out.print("Enter your desired balance threshold: $");
        double threshold = keyboardInput.nextDouble();

        if (threshold < 0 || !Double.isFinite(threshold)) {
            System.out.println("Please enter a valid non-negative threshold.");
            return; 
        }
        accountSelected.setBalanceThreshold(threshold);
        System.out.println("Balance threshold set to $" + threshold);
    }

    public int askAccountType() {
        System.out.println("What type of account would you like to create with us?");
        System.out.println("1) Checking");
        System.out.println("2) Savings");
        return keyboardInput.nextInt();
    }

    public void nameAccount(BankAccount account) {
        keyboardInput.nextLine();
        System.out.print("What would you like to name your account?");
        String name = keyboardInput.nextLine();
        account.setAccountName(name);
    }

    public void run() {
        int selection = -1;
        while (selection != EXIT_SELECTION) {
            checkMonthlyInterest();
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
        }
    }

    public void createAccount() {
        accounts.add(bank.createBankAccount());
    }

    public int getNumOfAccounts() {
        return accounts.size();
    }

    public void viewTransactionHistory() {
        BankAccount accountSelected = selectAccount("view the history of");

        if (accountSelected == null) {
            return;
        }

        List<String> history = accountSelected.getTransactionHistory();

        if (history.isEmpty()) {
            System.out.println("No transactions have occurred.");
            return;
        }
        
        System.out.println("Transaction History: ");
        for (int i = 0; i < history.size(); i++) {
            System.out.println(history.get(i));
        }
    }
    

    public void performTransfer() {
        BankAccount recipientAccount = selectRecipient();
        if (!canUseAccount(userAccount, "Transferring") || !canUseAccount(recipientAccount, "Transferring")) {
            return;
        }

        if (recipientAccount == userAccount) {
            System.out.println("You cannot transfer money to the same account!");
            return;
        }

        double transferAmount = readPositiveAmount("Enter the amount you would like to transfer: ", "Transfer");
        if (transferAmount < 0) {
            return;
        }

        if (transferAmount > userAccount.getBalance()) {
            System.out.println("Insufficient funds!");
            return;
        }

        double previousBalance = userAccount.getBalance();
        userAccount.transfer(recipientAccount, transferAmount);
        System.out.println("Transfer was successful! Your new balance is: $" + userAccount.getBalance());
        displayBalanceWarning(userAccount, previousBalance); 
    }

    public void performFreezeAccount() {
        BankAccount accountSelected = selectAccount("freeze");

        if (!canUseAccount(accountSelected, "Freezing")) {
            return;
        }

        accountSelected.freezeAccount();
        System.out.println("Account " + accountSelected.getAccountID() + " has been frozen.");

    }

    public void performUnfreezeAccount() {
        BankAccount accountSelected = selectAccount("unfreeze");
        if (accountSelected == null) {
            return;
        }

        if (!accountSelected.getFrozenStatus()) {
            System.out.println("That account is not frozen.");
        } else {
            accountSelected.unfreezeAccount();
            System.out.println("Account " + accountSelected.getAccountID() + " has been unfrozen.");
        }
    }

    public void performLoan() {
        BankAccount accountSelected = selectAccount("take a loan on");

        if (!canUseAccount(accountSelected, "Taking a loan")) {
            return;
        }

        System.out.print("How much would you like to borrow: ");
        double loanAmount = keyboardInput.nextDouble();

        if (!(loanAmount > 0)) {
            System.out.println("Loan amount must be positive.");
            return;
        }

        accountSelected.loan(loanAmount);
        System.out.println("Loan approved!");
        System.out.println("Your balance is: $" + accountSelected.getBalance());
        System.out.println("Your loan balance is: $" + accountSelected.getLoanBalance());
    }

    public void performPayBackLoan() {
        BankAccount accountSelected = selectAccount("pay back a loan on");

        if (!canUseAccount(accountSelected, "Paying back a loan")) {
            return;
        }

        if (accountSelected.getLoanBalance() <= 0) {
            System.out.println("That account has no outstanding loan.");
            return;
        }

        System.out.println("Your loan balance is: $" + accountSelected.getLoanBalance());
        double payment = readPositiveAmount("How much would you like to pay back: ", "Payment");

        if (payment < 0 || !canPayBack(accountSelected, payment)) {
            return;
        }

        double previousBalance = accountSelected.getBalance();
        accountSelected.payBackLoan(payment);
        displayLoanPaymentSuccess(accountSelected);
        displayBalanceWarning(accountSelected, previousBalance); 
    }

    public void performViewLoanBalance() {
        BankAccount accountSelected = selectAccount("check the loan on");

        if (accountSelected == null) {
            return;
        }

        double loanBalance = accountSelected.getLoanBalance();

        if (loanBalance <= 0) {
            System.out.println("Account " + accountSelected.getAccountID() + " has no outstanding loan.");
        } else {
            System.out.println("Loan balance for account # "
                    + accountSelected.getAccountID() + ": $" + loanBalance);
        }
    }

    public void performCloseAccount() {
        BankAccount accountSelected = selectAccount("close");

        if (!canUseAccount(accountSelected, "Closing")) {
            return;
        }
        if (!canClose(accountSelected)) {
            return;
        }

        accountSelected.closeAccount();
        System.out.println("Account " + accountSelected.getAccountID() + " has been closed.");
    }

    private boolean canClose(BankAccount account) {
        double remaining = account.getBalance() - account.getLoanBalance();

        if (remaining < 0) {
            System.out.println("Pay off your loan, or cover the negative balance, before closing.");
            return false;
        }
        if (remaining > account.getRemainingDailyLimit()) {
            System.out.println("Your balance exceeds today's remaining withdrawal limit, so the account can't be closed yet.");
            return false;
        }
        return true;
    }

    private double readPositiveAmount(String prompt, String name) {
        System.out.print(prompt);
        double amount = keyboardInput.nextDouble();

        if (!(amount > 0)) {
            System.out.println(name + " amount must be positive.");
            return -1;
        }
        return amount;
    }

    private boolean canPayBack(BankAccount account, double payment) {
        if (payment > account.getLoanBalance()) {
            System.out.println("Payment exceeds your loan balance.");
            return false;
        }
        if (payment > account.getBalance()) {
            System.out.println("Insufficient funds.");
            return false;
        }
        return true;
    }

    private BankAccount selectAccount(String action) {
        System.out.println("Which account would you like to " + action + "?");
        for (int i = 0; i < getNumOfAccounts(); i++) {
            BankAccount currentAccount = accounts.get(i);
            System.out.println((i + 1) + ") Account " + currentAccount.getAccountID() + " (" + currentAccount.getAccountName() + ")");
        }
        int choice = keyboardInput.nextInt();

        if (choice < 1 || choice > getNumOfAccounts()) {
            System.out.println("Invalid account selection.");
            return null;
        }

        return accounts.get(choice - 1);
    }

    private boolean canUseAccount(BankAccount account, String action) {
        if (account == null) {
            return false;
        }
        if (account.getFrozenStatus()) {
            System.out.println("That account is frozen. " + action + " is not allowed.");
            return false;
        }
        if (!account.isAccountOpen()) {
            System.out.println("That account is closed.");
            return false;
        }
        return true;
    }

    private BankAccount selectRecipient() {
        System.out.print("Enter the recipient's account ID: ");
        int recipientID = keyboardInput.nextInt();

        BankAccount recipientAccount = bank.findAccount(recipientID);

        if (recipientAccount == null) {
            System.out.println("Account not found.");
        }
        return recipientAccount;
    }

    private void displayWithdrawalFailure(BankAccount account) {
        System.out.println("Withdrawal failed! ");
        System.out.println("Daily withdrawal limit has been reached or exceeded! ");
        System.out.println("Daily limit remaining: $" + account.getRemainingDailyLimit());
    }

    private void displayWithdrawalSuccess(BankAccount account, boolean overdraft) {
        System.out.println("Withdrawal successful!"); 
        if (overdraft) {
            System.out.println("An overdraft fee of $" + account.getOverdraftFee() + " has been charged.");
        }
        System.out.println("New balance is: $" + account.getBalance());
    }

    private void displayBalanceWarning(BankAccount account, double previousBalance) {
        if (account.shouldWarnLowBalance(previousBalance)) {
            System.out.println("Warning! Your balance has fallen below your threshold of $" + account.getBalanceThreshold());
        }
    }

    private void displayLoanPaymentSuccess(BankAccount account) {
        System.out.println("Payment successful!");
        System.out.println("Your balance is: $" + account.getBalance());
        System.out.println("Remaining loan balance: $" + account.getLoanBalance());
    }

    private void checkMonthlyInterest(){
        for (int i = 0; i < accounts.size(); i++) {
            BankAccount account = accounts.get(i);
            double interest = account.applyMonthlyInterest(YearMonth.now());
            displayInterestEarned(account, interest);
        }
    }

    private void displayInterestEarned(BankAccount account, double interest) {
        if (interest > 0) {
            System.out.println("Monthly interest earned for " + account.getAccountName() + ": $" + interest);
        }
    }

    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }

}
