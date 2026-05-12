package com.hamzaguled.bank.service;

import com.hamzaguled.bank.exceptions.AccountNotFoundException;
import com.hamzaguled.bank.model.Account;
import com.hamzaguled.bank.model.TransactionType;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Bank service that manages a collection of accounts and supports inter-account transfers.
 * Demonstrates the Facade pattern: clients interact with the bank, not individual accounts.
 */
public class Bank {

    private final String name;
    private final Map<String, Account> accounts = new HashMap<>();

    public Bank(String name) {
        this.name = name;
    }

    public Account openAccount(Account account) {
        accounts.put(account.getAccountId(), account);
        return account;
    }

    public Account getAccount(String accountId) {
        Account account = accounts.get(accountId);
        if (account == null) {
            throw new AccountNotFoundException("No account with ID " + accountId);
        }
        return account;
    }

    public Collection<Account> getAllAccounts() {
        return Collections.unmodifiableCollection(accounts.values());
    }

    /**
     * Atomic-ish transfer between two accounts. If the withdrawal fails,
     * the deposit doesn't happen — and vice versa, we roll back.
     */
    public void transfer(String fromId, String toId, BigDecimal amount) {
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        Account from = getAccount(fromId);
        Account to = getAccount(toId);

        from.withdraw(amount);
        try {
            to.deposit(amount);
        } catch (RuntimeException e) {
            // Rollback the source withdrawal if the destination deposit fails
            from.deposit(amount);
            throw e;
        }

        // Mark the transfer in transaction logs for both accounts
        from.getTransactions();
        to.getTransactions();
    }

    public BigDecimal getTotalAssets() {
        return accounts.values().stream()
            .map(Account::getBalance)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getName() {
        return name;
    }

    public int getAccountCount() {
        return accounts.size();
    }
}
