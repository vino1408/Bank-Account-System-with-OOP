package com.bank;

import java.math.BigDecimal;
import java.util.Scanner;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        Bank bank = new Bank();
        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;
            while (running) {
                printMenu();
                String choice = scanner.nextLine().trim();
                try {
                    switch (choice) {
                        case "1" -> openAccount(scanner, bank);
                        case "2" -> changeBalance(scanner, bank, true);
                        case "3" -> changeBalance(scanner, bank, false);
                        case "4" -> transfer(scanner, bank);
                        case "5" -> printStatement(scanner, bank);
                        case "6" -> running = false;
                        default -> System.out.println("Choose an option from 1 to 6.");
                    }
                } catch (IllegalArgumentException | InsufficientFundsException exception) {
                    System.out.println("Error: " + exception.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("""

                === Bank Account System ===
                1. Open an account
                2. Deposit
                3. Withdraw
                4. Transfer
                5. Print a statement
                6. Exit
                Enter choice:""");
    }

    private static void openAccount(Scanner scanner, Bank bank) {
        System.out.println("Account type (S = savings, C = current):");
        String type = scanner.nextLine().trim().toUpperCase();
        String number = readText(scanner, "Account number:");
        String holder = readText(scanner, "Account holder name:");
        BigDecimal openingBalance = readAmount(scanner, "Opening balance:");

        Account account;
        if ("S".equals(type)) {
            BigDecimal minimumBalance = readAmount(scanner, "Minimum balance:");
            BigDecimal interestRate = readAmount(scanner, "Annual interest rate (e.g. 0.03 for 3%):");
            account = new SavingsAccount(number, holder, openingBalance, minimumBalance, interestRate);
        } else if ("C".equals(type)) {
            BigDecimal overdraftLimit = readAmount(scanner, "Overdraft limit:");
            account = new CurrentAccount(number, holder, openingBalance, overdraftLimit);
        } else {
            throw new IllegalArgumentException("Account type must be S or C");
        }

        bank.openAccount(account);
        System.out.println("Account opened successfully.");
    }

    private static void changeBalance(Scanner scanner, Bank bank, boolean deposit) {
        Account account = bank.getAccount(readText(scanner, "Account number:"));
        BigDecimal amount = readAmount(scanner, "Amount:");
        if (deposit) {
            account.deposit(amount);
            System.out.println("Deposit completed.");
        } else {
            account.withdraw(amount);
            System.out.println("Withdrawal completed.");
        }
    }

    private static void transfer(Scanner scanner, Bank bank) {
        String from = readText(scanner, "From account number:");
        String to = readText(scanner, "To account number:");
        BigDecimal amount = readAmount(scanner, "Amount:");
        bank.transfer(from, to, amount);
        System.out.println("Transfer completed.");
    }

    private static void printStatement(Scanner scanner, Bank bank) {
        Account account = bank.getAccount(readText(scanner, "Account number:"));
        System.out.printf("%nStatement for %s (%s)%n", account.getHolderName(), account.getAccountNumber());
        System.out.printf("%-22s %-14s %12s %14s%n", "Date", "Type", "Amount", "Balance");
        for (Transaction transaction : account.getTransactions()) {
            System.out.printf(
                    "%-22s %-14s %12s %14s%n",
                    transaction.date(),
                    transaction.type(),
                    transaction.amount().toPlainString(),
                    transaction.balanceAfter().toPlainString());
        }
    }

    private static String readText(Scanner scanner, String prompt) {
        System.out.println(prompt);
        return scanner.nextLine().trim();
    }

    private static BigDecimal readAmount(Scanner scanner, String prompt) {
        System.out.println(prompt);
        return new BigDecimal(scanner.nextLine().trim());
    }
}
