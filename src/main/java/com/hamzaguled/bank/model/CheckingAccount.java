package com.hamzaguled.bank.model;

import java.math.BigDecimal;

/**
 * Checking account with an optional overdraft limit. Allows withdrawals
 * that take the balance into the negative, up to the configured limit.
 */
public class CheckingAccount extends Account {

    private final BigDecimal overdraftLimit;

    public CheckingAccount(String accountHolder, BigDecimal openingBalance, BigDecimal overdraftLimit) {
        super(accountHolder, openingBalance);
        if (overdraftLimit == null || overdraftLimit.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative");
        }
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    public BigDecimal getAvailableBalance() {
        return getBalance().add(overdraftLimit);
    }

    @Override
    public void accrueInterest() {
        // Checking accounts don't accrue interest
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    public String getAccountType() {
        return "Checking";
    }
}
