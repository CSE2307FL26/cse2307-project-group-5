package main;

import java.util.Scanner;

import java.util.ArrayList; 
import java.util.List;

public class MainMenu {

    private static final int EXIT_SELECTION = 5;
	private static final int MAX_SELECTION = 5;

    private BankAccount userAccount;
	private ArrayList<BankAccount> accounts;
    private Scanner keyboardInput;
    private Bank bank;

    public MainMenu() {
        this.userAccount = new BankAccount();
        this.keyboardInput = new Scanner(System.in);
        this.accounts = new ArrayList<>();
        this.accounts.add(userAccount);
        this.bank = new Bank();
    }

    public void displayOptions() {
        System.out.println("Welcome to the 237 Bank App!");
        
        System.out.println("1. Make a deposit");

        System.out.println("2. Make a withdrawl");

        System.out.println("3. View account balances");

        System.out.println("4. View Transaction History");

        System.out.println("5. Exit the app");

    }

    public int getUserSelection(int max) {
        int selection = -1;
        while(selection < 1 || selection > max) {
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
                performWithdrawl();
                break;
            case 3:
                performViewAccountBalances();
                break;
            case 4:
                viewTransactionHistory();
                break;
            case 5:
                break;

        }
    }

    public void performDeposit() {
        double depositAmount = -1;
        while(depositAmount < 0) {
            System.out.print("How much would you like to deposit: ");
            depositAmount = keyboardInput.nextInt();
        }
        userAccount.deposit(depositAmount);
    }

    public void performWithdrawl() {
        double withdrawalAmount = -1;

        while(withdrawalAmount < 0) {
            System.out.print("How much would you like to withdraw: ");
            withdrawalAmount = keyboardInput.nextDouble();
        }

        boolean overdraft = userAccount.isOverdraft(withdrawalAmount);

        if (userAccount.withdraw(withdrawalAmount)){
            System.out.println("Withdrawal successful!");

            if(overdraft){
                System.out.println("An overdraft fee of $" + 
                    userAccount.getOverdraftFee() + "has been charged.");
            }
            System.out.println("New balance is: $" + userAccount.getBalance());
        } else{
        System.out.println("Sorry! Withdrawal has failed! There could be a few reasons for this!");
        System.out.println("Daily withdrawal limit has been reached or the withdrawal amount exceeds the remaining daily limit!");
        System.out.println("Daily limit remaining: $" + userAccount.getRemainingDailyLimit());
       }
    }

    public void performViewAccountBalances(){
        if (getNumOfAccounts() == 0){
            System.out.println("You do not currently have any accounts with us.");
            return;
        }

        System.out.println("Which account would you like to access?");
        for (int i = 0; i < getNumOfAccounts(); i++){
            BankAccount currentAccount = accounts.get(i);
            System.out.println((i+1) + ") Account " + currentAccount.getAccountID()+1);
        }

        int choice = keyboardInput.nextInt();

        BankAccount accountSelected = accounts.get(choice-1);
        System.out.println("Balance for account # " + accountSelected.getAccountID()+1 + ": $" + accountSelected.getBalance());
    }


    public void run() {
        int selection = -1;
        while(selection != EXIT_SELECTION) {
            displayOptions();
            selection = getUserSelection(MAX_SELECTION);
            processInput(selection);
        }
    }
    public void createAccount() {
        accounts.add(new BankAccount());
    }

    public int getNumOfAccounts() {
        return accounts.size();
    }
 
    public void viewTransactionHistory() {
        List<String> history = userAccount.getTransactionHistory();

        if(history.isEmpty()) {
            System.out.println("No transactions have occurred.");
        } else {
            System.out.println("Transaction History: ");
            
            for (int i = 0; i < history.size(); i++){
                System.out.println(history.get(i));
            }
        }
    }
    



    public static void main(String[] args) {
        MainMenu bankApp = new MainMenu();
        bankApp.run();
    }

}
