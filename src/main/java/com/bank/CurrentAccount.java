package com.bank;

import java.math.BigDecimal;

public final class CurrentAccount extends Account {
    private final BigDecimal overdraftLimit;

    public CurrentAccount(
            String accountNumber,
            String holderName,
            BigDecimal openingBalance,
            BigDecimal overdraftLimit) {
        super(accountNumber, holderName, openingBalance);
        if (overdraftLimit == null || overdraftLimit.signum() < 0) {
            throw new IllegalArgumentException("Overdraft limit must not be negative");
        }
        this.overdraftLimit = overdraftLimit;
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    protected boolean canWithdraw(BigDecimal amount) {
        return getBalance().subtract(amount).compareTo(overdraftLimit.negate()) >= 0;
    }
}
