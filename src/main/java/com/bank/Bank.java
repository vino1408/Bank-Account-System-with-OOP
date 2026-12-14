package com.bank;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public final class Bank {
    private final Map<String, Account> accounts = new LinkedHashMap<>();

    public synchronized void openAccount(Account account) {
        if (account == null) {
            throw new IllegalArgumentException("Account must not be null");
        }
        if (accounts.containsKey(account.getAccountNumber())) {
            throw new IllegalArgumentException("Account number already exists");
        }
        accounts.put(account.getAccountNumber(), account);
    }

    public synchronized Account getAccount(String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("No account found with number " + accountNumber);
        }
        return account;
    }

    public synchronized Collection<Account> getAccounts() {
        return java.util.List.copyOf(accounts.values());
    }

    public void transfer(String fromAccountNumber, String toAccountNumber, BigDecimal amount) {
        Account source = getAccount(fromAccountNumber);
        Account destination = getAccount(toAccountNumber);
        if (source == destination) {
            throw new IllegalArgumentException("Source and destination accounts must be different");
        }
        Account.requirePositive(amount, "Transfer amount");

        source.transferOut(amount);
        destination.transferIn(amount);
    }
}
