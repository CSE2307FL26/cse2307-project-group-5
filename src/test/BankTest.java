package test;

import main.BankAccount;
import main.MainMenu;
import main.Bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

public class BankTest {
    
    @Test
    public void testMakeAccountID(){
        Bank testBank = new Bank();

        int firstID = testBank.makeAccountID();
        int secondID = testBank.makeAccountID();

        assertEquals(100001, firstID);
        assertEquals(100002, secondID);
    }

    @Test
    public void testUniqueAccountIDs() {
        Bank bank = new Bank();

        BankAccount firstAccount = bank.createBankAccount();
        BankAccount secondAccount = bank.createBankAccount();
        BankAccount thirdAccount = bank.createBankAccount();

        assertEquals(100001, firstAccount.getAccountID());
        assertEquals(100002, secondAccount.getAccountID());
        assertEquals(100003, thirdAccount.getAccountID());
    }

    @Test
    public void testCreateBankAccount(){
        Bank testBank = new Bank();

        BankAccount testAccount = testBank.createBankAccount();

        assertEquals(100001, testAccount.getAccountID());
    }

    @Test
    public void testFindAccount(){
        Bank testBank = new Bank();

        BankAccount testCreatedAccount = testBank.createBankAccount();
        BankAccount testFoundAccount = testBank.findAccount(testCreatedAccount.getAccountID());

        assertSame(testCreatedAccount,testFoundAccount);
    }

    @Test
    public void testAccountNotFound(){
        Bank testBank = new Bank();

        testBank.createBankAccount();

        assertNull(testBank.findAccount(999));
    }

    @Test
    public void testTransferToCustomerAccount() {
        Bank bank = new Bank();

        BankAccount startingAccount = bank.createBankAccount();
        BankAccount targetAccount = bank.createBankAccount();

        startingAccount.deposit(100);

        BankAccount recipientAccount = bank.findAccount(targetAccount.getAccountID());
        startingAccount.transfer(recipientAccount, 40);

        assertEquals(60, startingAccount.getBalance(), 0.01);
        assertEquals(40, targetAccount.getBalance(), 0.01);
    }
}
