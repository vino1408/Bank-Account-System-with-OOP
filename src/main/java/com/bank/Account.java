package com.bank;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public abstract class Account {
    private final String accountNumber;
    private final String holderName;
    private BigDecimal balance;
    private final List<Transaction> transactions = new ArrayList<>();

    protected Account(String accountNumber, String holderName, BigDecimal openingBalance) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number must not be blank");
        }
        if (holderName == null || holderName.isBlank()) {
            throw new IllegalArgumentException("Holder name must not be blank");
        }
        requireNonNegative(openingBalance, "Opening balance");
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = openingBalance;
        record(TransactionType.OPENING, openingBalance);
    }

    public final String getAccountNumber() {
        return accountNumber;
    }

    public final String getHolderName() {
        return holderName;
    }

    public final synchronized BigDecimal getBalance() {
        return balance;
    }

    public final synchronized List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }

    public final synchronized void deposit(BigDecimal amount) {
        requirePositive(amount, "Deposit amount");
        balance = balance.add(amount);
        record(TransactionType.DEPOSIT, amount);
    }

    public final synchronized void withdraw(BigDecimal amount) {
        requirePositive(amount, "Withdrawal amount");
        if (!canWithdraw(amount)) {
            throw new InsufficientFundsException(
                    "Withdrawal exceeds the available funds for account " + accountNumber);
        }
        balance = balance.subtract(amount);
        record(TransactionType.WITHDRAWAL, amount);
    }

    protected abstract boolean canWithdraw(BigDecimal amount);

    final synchronized void transferOut(BigDecimal amount) {
        requirePositive(amount, "Transfer amount");
        if (!canWithdraw(amount)) {
            throw new InsufficientFundsException(
                    "Transfer exceeds the available funds for account " + accountNumber);
        }
        balance = balance.subtract(amount);
        record(TransactionType.TRANSFER_OUT, amount);
    }

    final synchronized void transferIn(BigDecimal amount) {
        requirePositive(amount, "Transfer amount");
        balance = balance.add(amount);
        record(TransactionType.TRANSFER_IN, amount);
    }

    protected final synchronized void creditInterest(BigDecimal amount) {
        requirePositive(amount, "Interest amount");
        balance = balance.add(amount);
        record(TransactionType.INTEREST, amount);
    }

    private void record(TransactionType type, BigDecimal amount) {
        transactions.add(new Transaction(LocalDateTime.now(), type, amount, balance));
    }

    protected static void requirePositive(BigDecimal amount, String label) {
        Objects.requireNonNull(amount, label + " must not be null");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException(label + " must be greater than zero");
        }
    }

    private static void requireNonNegative(BigDecimal amount, String label) {
        Objects.requireNonNull(amount, label + " must not be null");
        if (amount.signum() < 0) {
            throw new IllegalArgumentException(label + " must not be negative");
        }
    }
}
