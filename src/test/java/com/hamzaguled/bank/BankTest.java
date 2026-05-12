package com.hamzaguled.bank;

import com.hamzaguled.bank.exceptions.AccountNotFoundException;
import com.hamzaguled.bank.exceptions.InsufficientFundsException;
import com.hamzaguled.bank.exceptions.InvalidAmountException;
import com.hamzaguled.bank.model.CheckingAccount;
import com.hamzaguled.bank.model.SavingsAccount;
import com.hamzaguled.bank.model.TransactionType;
import com.hamzaguled.bank.service.Bank;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class BankTest {

    private Bank bank;
    private SavingsAccount savings;
    private CheckingAccount checking;

    @BeforeEach
    void setUp() {
        bank = new Bank("Test Bank");
        savings = (SavingsAccount) bank.openAccount(
            new SavingsAccount("Alice", new BigDecimal("1000.00"), new BigDecimal("0.05"))
        );
        checking = (CheckingAccount) bank.openAccount(
            new CheckingAccount("Bob", new BigDecimal("500.00"), new BigDecimal("200.00"))
        );
    }

    // Account creation

    @Test
    void openingAccountAssignsUniqueId() {
        assertNotNull(savings.getAccountId());
        assertNotEquals(savings.getAccountId(), checking.getAccountId());
    }

    @Test
    void rejectBlankAccountHolder() {
        assertThrows(IllegalArgumentException.class,
            () -> new SavingsAccount("", BigDecimal.TEN, BigDecimal.ZERO));
    }

    @Test
    void rejectNegativeOpeningBalance() {
        assertThrows(IllegalArgumentException.class,
            () -> new SavingsAccount("Alice", new BigDecimal("-1.00"), BigDecimal.ZERO));
    }

    // Deposits

    @Test
    void depositIncreasesBalance() {
        savings.deposit(new BigDecimal("250.00"));
        assertEquals(0, new BigDecimal("1250.00").compareTo(savings.getBalance()));
    }

    @Test
    void depositRejectsZero() {
        assertThrows(InvalidAmountException.class,
            () -> savings.deposit(BigDecimal.ZERO));
    }

    @Test
    void depositRejectsNegative() {
        assertThrows(InvalidAmountException.class,
            () -> savings.deposit(new BigDecimal("-50.00")));
    }

    // Withdrawals

    @Test
    void withdrawDecreasesBalance() {
        savings.withdraw(new BigDecimal("300.00"));
        assertEquals(0, new BigDecimal("700.00").compareTo(savings.getBalance()));
    }

    @Test
    void withdrawRejectsAmountExceedingBalanceOnSavings() {
        assertThrows(InsufficientFundsException.class,
            () -> savings.withdraw(new BigDecimal("2000.00")));
    }

    @Test
    void checkingAllowsOverdraftUpToLimit() {
        checking.withdraw(new BigDecimal("650.00"));
        assertEquals(0, new BigDecimal("-150.00").compareTo(checking.getBalance()));
    }

    @Test
    void checkingRejectsWithdrawalBeyondOverdraft() {
        assertThrows(InsufficientFundsException.class,
            () -> checking.withdraw(new BigDecimal("800.00")));
    }

    // Interest

    @Test
    void savingsAccruesInterest() {
        BigDecimal before = savings.getBalance();
        savings.accrueInterest();
        assertTrue(savings.getBalance().compareTo(before) > 0,
            "Interest should increase balance");
    }

    @Test
    void checkingDoesNotAccrueInterest() {
        BigDecimal before = checking.getBalance();
        checking.accrueInterest();
        assertEquals(0, before.compareTo(checking.getBalance()));
    }

    // Transfers

    @Test
    void transferMovesFundsBetweenAccounts() {
        bank.transfer(savings.getAccountId(), checking.getAccountId(), new BigDecimal("200.00"));
        assertEquals(0, new BigDecimal("800.00").compareTo(savings.getBalance()));
        assertEquals(0, new BigDecimal("700.00").compareTo(checking.getBalance()));
    }

    @Test
    void transferRollsBackOnFailure() {
        BigDecimal originalBalance = savings.getBalance();
        assertThrows(InsufficientFundsException.class,
            () -> bank.transfer(savings.getAccountId(), checking.getAccountId(), new BigDecimal("99999.00")));
        // Savings balance should be unchanged because the withdrawal itself failed
        assertEquals(0, originalBalance.compareTo(savings.getBalance()));
    }

    @Test
    void transferToSameAccountIsRejected() {
        assertThrows(IllegalArgumentException.class,
            () -> bank.transfer(savings.getAccountId(), savings.getAccountId(), new BigDecimal("50.00")));
    }

    // Bank

    @Test
    void getAccountThrowsForUnknownId() {
        assertThrows(AccountNotFoundException.class, () -> bank.getAccount("INVALID"));
    }

    @Test
    void totalAssetsSumsAllAccounts() {
        assertEquals(0, new BigDecimal("1500.00").compareTo(bank.getTotalAssets()));
    }

    // Transaction history

    @Test
    void openingDepositIsRecorded() {
        assertEquals(1, savings.getTransactions().size());
        assertEquals(TransactionType.DEPOSIT, savings.getTransactions().get(0).getType());
    }

    @Test
    void transactionHistoryIsImmutable() {
        assertThrows(UnsupportedOperationException.class,
            () -> savings.getTransactions().clear());
    }
}
