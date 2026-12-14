package test;

import main.BankAccount;
import main.MainMenu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.List;
import java.time.YearMonth;

import org.junit.jupiter.api.Test;

public class BankAccountTest {

    @Test
    public void testDeposit() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);
        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testWithdrawal() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(100);
        assertTrue(testAccount.withdraw(50));

        assertEquals(50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testInvalidDeposit() {
        BankAccount testAccount = new BankAccount();
        try {
            testAccount.deposit(-50);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testCreateAdditionalAccount() {
        MainMenu testMenu = new MainMenu();
        testMenu.createAccount();
        testMenu.createAccount();
        assertEquals(3, testMenu.getNumOfAccounts());
    }

    @Test
    public void testNewAccountIsOpen() {
        BankAccount testAccount = new BankAccount();
        assertTrue(testAccount.isAccountOpen());
    }

    @Test
    public void testCloseEmptyAccount() {
        BankAccount emptyAccount = new BankAccount();

        emptyAccount.closeAccount();
        assertFalse(emptyAccount.isAccountOpen());
    }

    @Test
    public void testCloseNonEmptyAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(50);
        testAccount.closeAccount();
        assertFalse(testAccount.isAccountOpen());
        assertEquals(0, testAccount.getBalance(), .01);
    }

    @Test
    public void testCloseOneOfMultipleAccounts() {
        BankAccount firstAccount = new BankAccount();
        BankAccount secondAccount = new BankAccount();
        ArrayList<BankAccount> accounts = new ArrayList<>();

        accounts.add(firstAccount);
        accounts.add(secondAccount);

        firstAccount.closeAccount();
        assertFalse(firstAccount.isAccountOpen());
        assertTrue(secondAccount.isAccountOpen());
    }

    @Test
    public void testDepositIntoClosedAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.closeAccount();

        assertThrows(IllegalStateException.class, () -> testAccount.deposit(50));
        assertEquals(0, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testWithdrawFromClosedAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(50);
        testAccount.closeAccount();

        assertThrows(IllegalStateException.class, () -> testAccount.withdraw(50));
    }

    @Test
    public void testValidTransfer() {
        BankAccount startingAccount = new BankAccount();
        BankAccount targetAccount = new BankAccount();

        startingAccount.deposit(60);
        startingAccount.transfer(targetAccount, 50);

        assertEquals(10, startingAccount.getBalance(), 0.01);
        assertEquals(50, targetAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferFromOpenAccountToClosedAccount() {
        BankAccount startingAccount = new BankAccount();
        BankAccount targetAccount = new BankAccount();

        startingAccount.deposit(60);
        targetAccount.closeAccount();

        assertThrows(IllegalStateException.class, () -> startingAccount.transfer(targetAccount, 50));

        assertEquals(60, startingAccount.getBalance(), 0.01);
        assertEquals(0, targetAccount.getBalance(), 0.01);

    }

    @Test
    public void testTransferFromClosedAccountToOpenAccount() {
        BankAccount startingAccount = new BankAccount();
        BankAccount targetAccount = new BankAccount();

        startingAccount.deposit(60);
        startingAccount.closeAccount();

        assertThrows(IllegalStateException.class, () -> startingAccount.transfer(targetAccount, 50));
        assertEquals(0, startingAccount.getBalance(), 0.01);
        assertEquals(0, targetAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferFromClosedAccountToClosedAccount() {
        BankAccount startingAccount = new BankAccount();
        BankAccount targetAccount = new BankAccount();

        startingAccount.deposit(60);
        startingAccount.closeAccount();
        targetAccount.closeAccount();

        assertThrows(IllegalStateException.class, () -> startingAccount.transfer(targetAccount, 50));

        assertEquals(0, startingAccount.getBalance(), 0.01);
        assertEquals(0, targetAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferFromEmptyAccount() {
        BankAccount startingAccount = new BankAccount();
        BankAccount targetAccount = new BankAccount();

        assertThrows(IllegalArgumentException.class,
                () -> startingAccount.transfer(targetAccount, 50));

        assertEquals(0, startingAccount.getBalance(), 0.01);
        assertEquals(0, targetAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferFromAccountToItself() {
        BankAccount startingAccount = new BankAccount();

        startingAccount.deposit(60);

        try {
            startingAccount.transfer(startingAccount, 50);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }

        assertEquals(60, startingAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferZero() {
        BankAccount startingAccount = new BankAccount();
        BankAccount targetAccount = new BankAccount();

        startingAccount.deposit(60);

        assertThrows(IllegalArgumentException.class,
                () -> startingAccount.transfer(targetAccount, 0));

        assertEquals(60, startingAccount.getBalance(), 0.01);
        assertEquals(0, targetAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferNegativeAmount() {
        BankAccount startingAccount = new BankAccount();
        BankAccount targetAccount = new BankAccount();

        startingAccount.deposit(60);

        assertThrows(IllegalArgumentException.class,
                () -> startingAccount.transfer(targetAccount, -10));

        assertEquals(60, startingAccount.getBalance(), 0.01);
        assertEquals(0, targetAccount.getBalance(), 0.01);
    }

    @Test
    public void checkBalanceForAnyAccount() {
        BankAccount checkingAccount = new BankAccount();
        BankAccount savingsAccount = new BankAccount();
        checkingAccount.deposit(100);
        savingsAccount.deposit(200);
        assertEquals(100, checkingAccount.getBalance(), 0.01);
        assertEquals(200, savingsAccount.getBalance(), 0.01);
    }

    @Test
    public void testEmptyTransactionHistory() {
        BankAccount testAccount = new BankAccount();

        assertEquals(0, testAccount.getTransactionHistory().size());
    }

    @Test
    public void testDepositHistory() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(50);

        List<String> history = testAccount.getTransactionHistory();

        assertEquals(1, history.size());
        assertEquals("Deposit: $50.0", history.get(0));
    }

    @Test
    public void testWithdrawalHistory() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);
        testAccount.withdraw(20);

        List<String> history = testAccount.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals("Withdrawal: $20.0", history.get(1));
    }

    @Test
    public void testMultipleTransactions() {
        BankAccount testAccount = new BankAccount();
        testAccount.deposit(100);
        testAccount.withdraw(20);
        testAccount.deposit(50);

        List<String> history = testAccount.getTransactionHistory();

        assertEquals(3, history.size());
        assertEquals("Deposit: $100.0", history.get(0));
        assertEquals("Withdrawal: $20.0", history.get(1));
        assertEquals("Deposit: $50.0", history.get(2));
    }

    // Loan Testing
    @Test
    public void testLoanToEmptyAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(50);

        assertEquals(50, testAccount.getBalance(), 0.01);
        assertEquals(50, testAccount.getLoanBalance(), 0.01);

    }

    @Test
    public void testLoanAlreadyMoneyInAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(50);
        testAccount.loan(50);

        assertEquals(100, testAccount.getBalance(), 0.01);
        assertEquals(50, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testLoanThenWithdraw() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(50);
        testAccount.withdraw(50);

        assertEquals(0, testAccount.getBalance(), 0.01);
        assertEquals(50, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testLoanToClosedAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.closeAccount();

        assertThrows(IllegalStateException.class, () -> testAccount.loan(50));

        assertEquals(0, testAccount.getBalance(), 0.01);
        assertEquals(0, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testLoanNegativeAmount() {
        BankAccount testAccount = new BankAccount();

        assertThrows(IllegalArgumentException.class, () -> testAccount.loan(-10));

        assertEquals(0, testAccount.getBalance(), 0.01);
        assertEquals(0, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testLoanZero() {
        BankAccount testAccount = new BankAccount();

        assertThrows(IllegalArgumentException.class, () -> testAccount.loan(0));

        assertEquals(0, testAccount.getBalance(), 0.01);
        assertEquals(0, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testPayBackLoan() {
        BankAccount testAccount = new BankAccount();
        testAccount.loan(50);
        // testAccount.deposit(100);
        testAccount.payBackLoan(50);

        assertEquals(0, testAccount.getBalance(), 0.01);
        assertEquals(0, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testPayBackLoanInsufficientFunds() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(50);
        testAccount.withdraw(25);

        assertThrows(IllegalArgumentException.class, () -> testAccount.payBackLoan(50));

        assertEquals(25, testAccount.getBalance(), 0.01);
        assertEquals(50, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testPayBackLoanPartialAmount() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(50);
        // testAccount.deposit(100);
        testAccount.payBackLoan(25);

        assertEquals(25, testAccount.getBalance(), 0.01);
        assertEquals(25, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testCloseFullAccountWithLoan() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(50);
        testAccount.deposit(50);

        testAccount.closeAccount();

        assertFalse(testAccount.isAccountOpen());
        assertEquals(0, testAccount.getBalance(), 0.01);
        assertEquals(0, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testCloseEmptyAccountWithLoan() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(50);
        testAccount.withdraw(50);

        assertThrows(IllegalStateException.class, () -> testAccount.closeAccount());

        assertTrue(testAccount.isAccountOpen());
        assertEquals(0, testAccount.getBalance(), 0.01);
        assertEquals(50, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testCloseAccountWithInsufficientFundsForLoan() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(50);
        testAccount.withdraw(25);

        assertThrows(IllegalStateException.class, () -> testAccount.closeAccount());

        assertTrue(testAccount.isAccountOpen());
        assertEquals(25, testAccount.getBalance(), 0.01);
        assertEquals(50, testAccount.getLoanBalance(), 0.01);
    }

    @Test
    public void testPayBackLoanWithNoLoan() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(50);
        assertThrows(IllegalArgumentException.class, () -> testAccount.payBackLoan(10));

        assertEquals(50, testAccount.getBalance(), 0.1);
    }

    @Test
    public void testPayBackZeroOrNegative() {

        BankAccount testAccount = new BankAccount();
        testAccount.loan(50);

        assertThrows(IllegalArgumentException.class, () -> testAccount.payBackLoan(0));
        assertThrows(IllegalArgumentException.class, () -> testAccount.payBackLoan(-5));

        assertEquals(50, testAccount.getLoanBalance(), 0.1);

    }

    @Test
    public void testMultipleLoansAccumulate() {

        BankAccount testAccount = new BankAccount();
        testAccount.loan(50);
        testAccount.loan(25);

        assertEquals(75, testAccount.getBalance(), 0.1);
        assertEquals(75, testAccount.getLoanBalance(), 0.1);
    }

    @Test
    public void testPayBackMoreThanLoan() {
        BankAccount testAccount = new BankAccount();
        testAccount.loan(50);
        testAccount.deposit(100);

        assertThrows(IllegalArgumentException.class, () -> testAccount.payBackLoan(100));

        assertEquals(150, testAccount.getBalance(), 0.1);
        assertEquals(50, testAccount.getLoanBalance(), 0.1);
    }

    @Test
    public void testPayBackLoanClosedAccount() {
        BankAccount testAccount = new BankAccount();
        testAccount.closeAccount();

        assertThrows(IllegalStateException.class, () -> testAccount.payBackLoan(10));
    }

    //Freezing Account Tests
    @Test
    public void testFreezeAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();

        assertTrue(testAccount.getFrozenStatus());
    }

    @Test
    public void testFreezeFrozenAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> testAccount.freezeAccount());

        assertTrue(testAccount.getFrozenStatus());
    }

    @Test
    public void testDepositIntoFrozenAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> testAccount.deposit(10));

        assertTrue(testAccount.getFrozenStatus());
        assertEquals(0, testAccount.getBalance(), 0.1);
    }

    @Test
    public void testLoanIntoFrozenAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> testAccount.loan(10));

        assertTrue(testAccount.getFrozenStatus());
        assertEquals(0, testAccount.getBalance(), 0.1);
        assertEquals(0, testAccount.getLoanBalance(), 0.1);
    }

    @Test
    public void testWithdrawFromFrozenAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(10);
        testAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> testAccount.withdraw(10));

        assertTrue(testAccount.getFrozenStatus());
        assertEquals(10, testAccount.getBalance(), 0.1);
    }

    @Test
    public void testTransferIntoFrozenAccount() {
        BankAccount startAccount = new BankAccount();
        BankAccount endAccount = new BankAccount();

        startAccount.deposit(20);
        endAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> startAccount.transfer(endAccount, 10));

        assertTrue(endAccount.getFrozenStatus());
        assertEquals(20, startAccount.getBalance(), 0.1);
        assertEquals(0, endAccount.getBalance(), 0.1);
    }

    @Test
    public void testTransferFromFrozenAccount() {
        BankAccount startAccount = new BankAccount();
        BankAccount endAccount = new BankAccount();

        startAccount.deposit(20);
        startAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> startAccount.transfer(endAccount, 10));

        assertTrue(startAccount.getFrozenStatus());
        assertEquals(20, startAccount.getBalance(), 0.1);
        assertEquals(0, endAccount.getBalance(), 0.1);
    }

    @Test
    public void testTransferFromFrozenAccountIntoFrozenAccount() {
        BankAccount startAccount = new BankAccount();
        BankAccount endAccount = new BankAccount();

        startAccount.deposit(20);
        startAccount.freezeAccount();
        endAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> startAccount.transfer(endAccount, 10));

        assertTrue(startAccount.getFrozenStatus());
        assertTrue(endAccount.getFrozenStatus());
        assertEquals(20, startAccount.getBalance(), 0.1);
        assertEquals(0, endAccount.getBalance(), 0.1);
    }

    @Test
    public void testFreezeAccountWithLoans() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(20);
        testAccount.freezeAccount();

        assertTrue(testAccount.getFrozenStatus());
        assertEquals(20, testAccount.getBalance(), 0.1);
        assertEquals(20, testAccount.getLoanBalance(), 0.1);
    }

    @Test
    public void testPayBackLoanFromFrozen() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(20);
        testAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> testAccount.payBackLoan(20));

        assertTrue(testAccount.getFrozenStatus());
        assertEquals(20, testAccount.getBalance(), 0.1);
        assertEquals(20, testAccount.getLoanBalance(), 0.1);
    }

    @Test
    public void testCloseFrozenAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        assertThrows(IllegalStateException.class, () -> testAccount.closeAccount());

        assertTrue(testAccount.getFrozenStatus());
        assertTrue(testAccount.isAccountOpen());
    }

    // testing unfreezing an account
    @Test
    public void testUnfreezeAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        testAccount.unfreezeAccount();

        assertFalse(testAccount.getFrozenStatus());

    }

    @Test
    public void testUnfreezeAccountThatIsNotFrozen() {
        BankAccount testAccount = new BankAccount();

        assertThrows(IllegalStateException.class, () -> testAccount.unfreezeAccount());

        assertFalse(testAccount.getFrozenStatus());

    }

    @Test
    public void testUnfreezeAccountTwice() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        testAccount.unfreezeAccount();
        assertThrows(IllegalStateException.class, () -> testAccount.unfreezeAccount());

        assertFalse(testAccount.getFrozenStatus());
    }

    @Test
    public void testUnfreezeRetainsBalance() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(20);
        testAccount.freezeAccount();
        testAccount.unfreezeAccount();

        assertEquals(20, testAccount.getBalance(), 0.1);
    }

    @Test
    public void testUnfreezeRetainsLoanBalance() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(20);
        testAccount.freezeAccount();
        testAccount.unfreezeAccount();

        assertEquals(20, testAccount.getBalance(), 0.1);
        assertEquals(20, testAccount.getLoanBalance(), 0.1);
    }

    @Test
    public void testDepositAfterUnfreeze() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        testAccount.unfreezeAccount();
        testAccount.deposit(20);

        assertEquals(20, testAccount.getBalance(), 0.1);
    }

    @Test
    public void testDepositAfterUnfreezeWithPreexistingBalance() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(20);
        testAccount.freezeAccount();
        testAccount.unfreezeAccount();
        testAccount.deposit(20);

        assertEquals(40, testAccount.getBalance(), 0.1);
    }

    @Test
    public void testWithdrawAfterUnfreeze() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(30);
        testAccount.freezeAccount();
        testAccount.unfreezeAccount();
        testAccount.withdraw(20);

        assertEquals(10, testAccount.getBalance(), 0.1);
    }

    @Test
    public void testLoanThenAfterUnfreezePaybackLoan() {
        BankAccount testAccount = new BankAccount();

        testAccount.loan(30);
        testAccount.freezeAccount();
        testAccount.unfreezeAccount();
        testAccount.payBackLoan(30);

        assertEquals(0, testAccount.getBalance(), 0.1);
        assertEquals(0, testAccount.getLoanBalance(), 0.1);
    }

    @Test
    public void testLoanAndPaybackLoanAfterUnfreeze() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        testAccount.unfreezeAccount();
        testAccount.loan(30);
        testAccount.payBackLoan(30);

        assertEquals(0, testAccount.getBalance(), 0.1);
        assertEquals(0, testAccount.getLoanBalance(), 0.1);
    }

    @Test
    public void testCloseAccountAfterUnfreeze() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        testAccount.unfreezeAccount();
        testAccount.closeAccount();

        assertFalse(testAccount.isAccountOpen());
    }

    @Test
    public void testRefreezeUnfrozenAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.freezeAccount();
        testAccount.unfreezeAccount();
        testAccount.freezeAccount();

        assertTrue(testAccount.getFrozenStatus());
        assertThrows(IllegalStateException.class, () -> testAccount.deposit(10));

    }

    @Test
    public void testTransferFromAccountAfterUnfreeze() {
        BankAccount startAccount = new BankAccount();
        BankAccount endAccount = new BankAccount();

        startAccount.deposit(30);
        startAccount.freezeAccount();
        startAccount.unfreezeAccount();
        startAccount.transfer(endAccount, 10);

        assertEquals(20, startAccount.getBalance(), 0.1);
        assertEquals(10, endAccount.getBalance(), 0.1);
    }

    @Test
    public void testTransferIntoAccountAfterUnfreeze() {
        BankAccount startAccount = new BankAccount();
        BankAccount endAccount = new BankAccount();

        startAccount.deposit(30);
        endAccount.freezeAccount();
        endAccount.unfreezeAccount();
        startAccount.transfer(endAccount, 10);

        assertEquals(20, startAccount.getBalance(), 0.1);
        assertEquals(10, endAccount.getBalance(), 0.1);
    }

    // testing overdraft fees
    @Test
    public void testWithdrawalWithOverdraft() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(100);
        assertTrue(testAccount.withdraw(120));

        assertEquals(-55, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testOverdraftFromEmptyAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.withdraw(50);

        assertEquals(-85, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testMultipleOverdrafts() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(50);
        testAccount.withdraw(60);
        testAccount.withdraw(20);

        assertEquals(-100, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testDepositAfterOverdraft() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(100);
        testAccount.withdraw(120);
        testAccount.deposit(100);

        assertEquals(45, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testOverdraftTransactionHistory() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(100);
        testAccount.withdraw(120);

        List<String> history = testAccount.getTransactionHistory();

        assertEquals(3, history.size());
        assertEquals("Deposit: $100.0", history.get(0));
        assertEquals("Withdrawal: $120.0", history.get(1));
        assertEquals("Overdraft Fee: $35.0", history.get(2));
    }

    @Test
    public void testIsOverdraft() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(100);

        assertTrue(testAccount.isOverdraft(120));
        assertFalse(testAccount.isOverdraft(50));
        assertFalse(testAccount.isOverdraft(100));
    }

    @Test
    public void testOverdraftExceedsDailyLimit() {
        BankAccount testAccount = new BankAccount();

        testAccount.deposit(100);

        assertFalse(testAccount.withdraw(1100));
        assertEquals(100, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testTransferTransactionHistory() {
        BankAccount startingAccount = new BankAccount(100001);
        BankAccount targetAccount = new BankAccount(100002);

        startingAccount.deposit(100);
        startingAccount.transfer(targetAccount, 40);

        List<String> startingHistory = startingAccount.getTransactionHistory();
        List<String> targetHistory = targetAccount.getTransactionHistory();

        assertEquals(2, startingHistory.size());
        assertEquals(1, targetHistory.size());

        assertEquals("Deposit: $100.0", startingHistory.get(0));
        assertEquals("Transfer to Account 100002: $40.0", startingHistory.get(1));
        assertEquals("Transfer from Account 100001: $40.0", targetHistory.get(0));
    }

    @Test
    public void testSetBalanceThreshold() {
        BankAccount testAccount = new BankAccount();

        testAccount.setBalanceThreshold(100.0);

        assertEquals(100.0, testAccount.getBalanceThreshold(), 0.01);
    }

    @Test 
    public void testUpdateBalanceThreshold() {
        BankAccount testAccount = new BankAccount();
        
        testAccount.setBalanceThreshold(100.0);
        testAccount.setBalanceThreshold(200.0);

        assertEquals(200.0, testAccount.getBalanceThreshold(), 0.01);
    }

    @Test
    public void testInvalidBalanceThreshold() {
        BankAccount testAccount = new BankAccount(); 
        
        try {
            testAccount.setBalanceThreshold(-100.0);
            fail();
        } catch (IllegalArgumentException e) {
            //do nothing, test passes
        }
    }

    @Test
    public void testLowBalanceWarning() {
        BankAccount testAccount = new BankAccount();
        
        testAccount.deposit(500);
        testAccount.setBalanceThreshold(100);

        double previousBalance = testAccount.getBalance();
        assertTrue(testAccount.withdraw(450));

        assertEquals(50, testAccount.getBalance(), 0.01);
        assertTrue(testAccount.shouldWarnLowBalance(previousBalance));
    }

    @Test
    public void testMonthlySavingsInterest() {
        BankAccount testAccount = new BankAccount();

        testAccount.setAccountType("Savings");
        testAccount.deposit(1000);

        testAccount.applyMonthlyInterest(YearMonth.now().plusMonths(1)); 
        assertEquals(1002.50, testAccount.getBalance(), 0.01);
    }

    @Test 
    public void testNoInterestForCheckingAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.setAccountType("Checking");
        testAccount.deposit(1000);

        testAccount.applyMonthlyInterest(YearMonth.now().plusMonths(1));
        assertEquals(1000, testAccount.getBalance(), 0.01); 
    }

    @Test
    public void testInterstAppliedOncePerMonth() {
        BankAccount testAccount = new BankAccount();

        testAccount.setAccountType("Savings");
        testAccount.deposit(1000);

        YearMonth nextMonth = YearMonth.now().plusMonths(1);

        testAccount.applyMonthlyInterest(nextMonth);
        testAccount.applyMonthlyInterest(nextMonth);

        assertEquals(1002.50, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testNoInterestinCreationMonth() {
        BankAccount testAccount = new BankAccount();

        testAccount.setAccountType("Savings");
        testAccount.deposit(1000);

        testAccount.applyMonthlyInterest(YearMonth.now());

        assertEquals(1000, testAccount.getBalance(), 0.01);
    }

    @Test
    public void testNoInterestOnEmptyAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.setAccountType("Savings");
        testAccount.applyMonthlyInterest(YearMonth.now().plusMonths(1));

        assertEquals(0, testAccount.getBalance(), 0.01);
    }

    @Test 
    public void testNoInterestOnClosedAccount() {
        BankAccount testAccount = new BankAccount();

        testAccount.setAccountType("Savings");
        testAccount.deposit(1000);
        testAccount.closeAccount();

        assertEquals(0, testAccount.applyMonthlyInterest(YearMonth.now().plusMonths(1)), 0.01);        
        assertFalse(testAccount.isAccountOpen());
    }

    @Test
    public void testInterestTransactionHistory() {
        BankAccount testAccount = new BankAccount();

        testAccount.setAccountType("Savings");
        testAccount.deposit(1000);
        testAccount.applyMonthlyInterest(YearMonth.now().plusMonths(1));

        List<String> history = testAccount.getTransactionHistory();

        assertEquals(2, history.size());
        assertEquals("Monthly Interest: $2.5", history.get(1));
    }

}
