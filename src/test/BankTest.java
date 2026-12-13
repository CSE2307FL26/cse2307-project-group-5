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
    public void testAcountNotFound(){
        Bank testBank = new Bank();

        testBank.createBankAccount();

        assertNull(testBank.findAccount(999));
    }
}
