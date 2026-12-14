package com.bank;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class SavingsAccount extends Account {
    private final BigDecimal minimumBalance;
    private final BigDecimal annualInterestRate;

    public SavingsAccount(
            String accountNumber,
            String holderName,
            BigDecimal openingBalance,
            BigDecimal minimumBalance,
            BigDecimal annualInterestRate) {
        super(accountNumber, holderName, openingBalance);
        if (minimumBalance == null || minimumBalance.signum() < 0) {
            throw new IllegalArgumentException("Minimum balance must not be negative");
        }
        if (openingBalance.compareTo(minimumBalance) < 0) {
            throw new IllegalArgumentException("Opening balance must meet the minimum balance");
        }
        if (annualInterestRate == null || annualInterestRate.signum() < 0) {
            throw new IllegalArgumentException("Interest rate must not be negative");
        }
        this.minimumBalance = minimumBalance;
        this.annualInterestRate = annualInterestRate;
    }

    public BigDecimal getMinimumBalance() {
        return minimumBalance;
    }

    public BigDecimal getAnnualInterestRate() {
        return annualInterestRate;
    }

    public synchronized void applyAnnualInterest() {
        BigDecimal interest = getBalance()
                .multiply(annualInterestRate)
                .setScale(2, RoundingMode.HALF_UP);
        if (interest.signum() > 0) {
            creditInterest(interest);
        }
    }

    @Override
    protected boolean canWithdraw(BigDecimal amount) {
        return getBalance().subtract(amount).compareTo(minimumBalance) >= 0;
    }
}
