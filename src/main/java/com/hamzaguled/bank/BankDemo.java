package com.hamzaguled.bank;

import com.hamzaguled.bank.model.CheckingAccount;
import com.hamzaguled.bank.model.SavingsAccount;
import com.hamzaguled.bank.service.Bank;

import java.math.BigDecimal;

/**
 * Demo of the bank account system. Run with: mvn exec:java
 */
public class BankDemo {

    public static void main(String[] args) {
        System.out.println("=== TaskFlow Bank Demo ===\n");

        Bank bank = new Bank("TaskFlow Bank");

        SavingsAccount savings = (SavingsAccount) bank.openAccount(
            new SavingsAccount("Alice Anderson", new BigDecimal("5000.00"), new BigDecimal("0.045"))
        );
        CheckingAccount checking = (CheckingAccount) bank.openAccount(
            new CheckingAccount("Bob Brown", new BigDecimal("1500.00"), new BigDecimal("500.00"))
        );

        System.out.println("Opened accounts:");
        System.out.println("  " + savings);
        System.out.println("  " + checking);
        System.out.println();

        System.out.println("Alice deposits $2,000...");
        savings.deposit(new BigDecimal("2000.00"));
        System.out.println("  New balance: $" + savings.getBalance());

        System.out.println("\nBob withdraws $1,800 (into overdraft)...");
        checking.withdraw(new BigDecimal("1800.00"));
        System.out.println("  New balance: $" + checking.getBalance());
        System.out.println("  Available (incl. overdraft): $" + checking.getAvailableBalance());

        System.out.println("\nTransferring $500 from Alice to Bob...");
        bank.transfer(savings.getAccountId(), checking.getAccountId(), new BigDecimal("500.00"));
        System.out.println("  Alice balance: $" + savings.getBalance());
        System.out.println("  Bob balance: $" + checking.getBalance());

        System.out.println("\nAccruing monthly interest on savings (4.5% annual)...");
        savings.accrueInterest();
        System.out.println("  Alice balance: $" + savings.getBalance());

        System.out.println("\n=== Alice's Transaction History ===");
        savings.getTransactions().forEach(t -> System.out.println("  " + t));

        System.out.println("\n=== Bank Summary ===");
        System.out.println("  Name: " + bank.getName());
        System.out.println("  Accounts: " + bank.getAccountCount());
        System.out.println("  Total assets: $" + bank.getTotalAssets());
    }
}
