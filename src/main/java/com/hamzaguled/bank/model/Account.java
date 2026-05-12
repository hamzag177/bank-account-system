package com.hamzaguled.bank.model;

import com.hamzaguled.bank.exceptions.InsufficientFundsException;
import com.hamzaguled.bank.exceptions.InvalidAmountException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

/**
 * Abstract base class for all bank account types.
 * Demonstrates the Template Method pattern: deposit and withdraw logic is shared,
 * but interest accrual is left to subclasses.
 */
public abstract class Account {

    private final String accountId;
    private final String accountHolder;
    private BigDecimal balance;
    private final List<Transaction> transactions;
    private final LocalDateTime createdAt;

    protected Account(String accountHolder, BigDecimal openingBalance) {
        if (accountHolder == null || accountHolder.isBlank()) {
            throw new IllegalArgumentException("Account holder name is required");
        }
        if (openingBalance == null || openingBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative");
        }
        this.accountId = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.accountHolder = accountHolder;
        this.balance = openingBalance.setScale(2, RoundingMode.HALF_UP);
        this.transactions = new ArrayList<>();
        this.createdAt = LocalDateTime.now();

        if (openingBalance.compareTo(BigDecimal.ZERO) > 0) {
            transactions.add(new Transaction(TransactionType.DEPOSIT, openingBalance, "Opening deposit"));
        }
    }

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        balance = balance.add(amount).setScale(2, RoundingMode.HALF_UP);
        transactions.add(new Transaction(TransactionType.DEPOSIT, amount, "Deposit"));
    }

    public void withdraw(BigDecimal amount) {
        validateAmount(amount);
        if (amount.compareTo(getAvailableBalance()) > 0) {
            throw new InsufficientFundsException(
                "Cannot withdraw " + amount + " — available balance is " + getAvailableBalance());
        }
        balance = balance.subtract(amount).setScale(2, RoundingMode.HALF_UP);
        transactions.add(new Transaction(TransactionType.WITHDRAWAL, amount, "Withdrawal"));
    }

    /** Subclasses define their own interest accrual behavior. */
    public abstract void accrueInterest();

    /** Available balance may differ from raw balance for accounts with credit limits. */
    public BigDecimal getAvailableBalance() {
        return balance;
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be positive");
        }
    }

    protected void recordTransaction(TransactionType type, BigDecimal amount, String description) {
        transactions.add(new Transaction(type, amount, description));
    }

    protected void setBalance(BigDecimal newBalance) {
        this.balance = newBalance.setScale(2, RoundingMode.HALF_UP);
    }

    // Getters
    public String getAccountId() { return accountId; }
    public String getAccountHolder() { return accountHolder; }
    public BigDecimal getBalance() { return balance; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public abstract String getAccountType();

    @Override
    public String toString() {
        return String.format("%s [%s] | Holder: %s | Balance: $%s",
            getAccountType(), accountId, accountHolder, balance);
    }
}
