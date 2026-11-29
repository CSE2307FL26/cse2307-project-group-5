package main;

import java.util.ArrayList;

public class Bank {
    private int accountID;
    private ArrayList<BankAccount> customerAccounts;



    public Bank(){
        this.accountID = 0;
        this.customerAccounts = new ArrayList<>();
    }

    public int makeAccountID(){
        int idNumber = this.accountID;
        this.accountID++;
        return idNumber;
    }

    public BankAccount createBankAccount() {
        BankAccount newAccount = new BankAccount(makeAccountID());
        customerAccounts.add(newAccount);
        return newAccount;
    }

    public BankAccount findAccount(int accountID){
        for(int i = 0; i < customerAccounts.size(); i++){
            BankAccount currentAccount = customerAccounts.get(i);

            if(currentAccount.getAccountID() == accountID){
                return currentAccount;
            }
        }
        return null;
    }
}
