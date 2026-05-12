package com.hamzaguled.bank.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Savings account with an annual interest rate. Interest is calculated monthly
 * (annual rate / 12) and added to the balance.
 */
public class SavingsAccount extends Account {

    private final BigDecimal annualInterestRate;

    public SavingsAccount(String accountHolder, BigDecimal openingBalance, BigDecimal annualInterestRate) {
        super(accountHolder, openingBalance);
        if (annualInterestRate == null || annualInterestRate.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative");
        }
        this.annualInterestRate = annualInterestRate;
    }

    @Override
    public void accrueInterest() {
        BigDecimal monthlyRate = annualInterestRate.divide(BigDecimal.valueOf(12), 6, RoundingMode.HALF_UP);
        BigDecimal interest = getBalance().multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
        if (interest.compareTo(BigDecimal.ZERO) > 0) {
            setBalance(getBalance().add(interest));
            recordTransaction(TransactionType.INTEREST, interest, "Monthly interest");
        }
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }
}
