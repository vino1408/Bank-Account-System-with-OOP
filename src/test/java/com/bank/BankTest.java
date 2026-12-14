package com.bank;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class BankTest {
    @Test
    void depositUpdatesBalanceAndHistory() {
        SavingsAccount account = savings("100.00", "25.00");

        account.deposit(money("30.50"));

        assertEquals(money("130.50"), account.getBalance());
        assertEquals(TransactionType.DEPOSIT, lastTransaction(account).type());
        assertEquals(money("130.50"), lastTransaction(account).balanceAfter());
    }

    @Test
    void depositAndWithdrawalRejectZeroAndNegativeAmounts() {
        SavingsAccount account = savings("100.00", "25.00");

        for (String amount : List.of("0.00", "-1.00")) {
            assertThrows(IllegalArgumentException.class, () -> account.deposit(money(amount)));
            assertThrows(IllegalArgumentException.class, () -> account.withdraw(money(amount)));
        }

        assertEquals(money("100.00"), account.getBalance());
        assertEquals(1, account.getTransactions().size());
    }

    @Test
    void savingsWithdrawalCanReachMinimumBalance() {
        SavingsAccount account = savings("100.00", "25.00");

        account.withdraw(money("75.00"));

        assertEquals(money("25.00"), account.getBalance());
        assertEquals(TransactionType.WITHDRAWAL, lastTransaction(account).type());
    }

    @Test
    void savingsWithdrawalBelowMinimumIsRejectedWithoutChangingBalance() {
        SavingsAccount account = savings("100.00", "25.00");

        assertThrows(InsufficientFundsException.class, () -> account.withdraw(money("75.01")));

        assertEquals(money("100.00"), account.getBalance());
        assertEquals(1, account.getTransactions().size());
    }

    @Test
    void currentAccountCanUseItsOverdraftLimit() {
        CurrentAccount account = current("100.00", "50.00");

        account.withdraw(money("150.00"));

        assertEquals(money("-50.00"), account.getBalance());
        assertThrows(InsufficientFundsException.class, () -> account.withdraw(money("0.01")));
    }

    @Test
    void transferUpdatesBothBalancesAndRecordsTransferTypes() {
        Bank bank = new Bank();
        SavingsAccount source = savings("100.00", "10.00");
        CurrentAccount destination = current("20.00", "0.00");
        bank.openAccount(source);
        bank.openAccount(destination);

        bank.transfer("source", "destination", money("40.00"));

        assertEquals(money("60.00"), source.getBalance());
        assertEquals(money("60.00"), destination.getBalance());
        assertEquals(TransactionType.TRANSFER_OUT, lastTransaction(source).type());
        assertEquals(TransactionType.TRANSFER_IN, lastTransaction(destination).type());
    }

    @Test
    void failedTransferLeavesDestinationUnchanged() {
        Bank bank = new Bank();
        SavingsAccount source = savings("100.00", "80.00");
        CurrentAccount destination = current("20.00", "0.00");
        bank.openAccount(source);
        bank.openAccount(destination);

        assertThrows(
                InsufficientFundsException.class,
                () -> bank.transfer("source", "destination", money("21.00")));

        assertEquals(money("100.00"), source.getBalance());
        assertEquals(money("20.00"), destination.getBalance());
        assertEquals(1, source.getTransactions().size());
        assertEquals(1, destination.getTransactions().size());
    }

    @Test
    void transferRejectsZeroAndNegativeAmountsWithoutChangingEitherAccount() {
        Bank bank = new Bank();
        SavingsAccount source = savings("100.00", "10.00");
        CurrentAccount destination = current("20.00", "0.00");
        bank.openAccount(source);
        bank.openAccount(destination);

        for (String amount : List.of("0.00", "-1.00")) {
            assertThrows(
                    IllegalArgumentException.class,
                    () -> bank.transfer("source", "destination", money(amount)));
        }

        assertEquals(money("100.00"), source.getBalance());
        assertEquals(money("20.00"), destination.getBalance());
        assertEquals(1, source.getTransactions().size());
        assertEquals(1, destination.getTransactions().size());
    }

    @Test
    void rejectsTransferBetweenSameAccount() {
        Bank bank = new Bank();
        bank.openAccount(savings("100.00", "10.00"));

        assertThrows(
                IllegalArgumentException.class,
                () -> bank.transfer("source", "source", money("10.00")));
    }

    private static SavingsAccount savings(String balance, String minimum) {
        return new SavingsAccount("source", "Test Holder", money(balance), money(minimum), money("0.02"));
    }

    private static CurrentAccount current(String balance, String overdraft) {
        return new CurrentAccount("destination", "Test Holder", money(balance), money(overdraft));
    }

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount);
    }

    private static Transaction lastTransaction(Account account) {
        List<Transaction> transactions = account.getTransactions();
        return transactions.get(transactions.size() - 1);
    }
}
