# Bank Account System

A Java 17 console application demonstrating object-oriented bank accounts, transaction history, and transfers.

## Features

- Abstract `Account` base class with private balance, deposit, and withdrawal operations.
- `SavingsAccount` with a minimum balance and configurable annual interest rate.
- `CurrentAccount` with an overdraft limit.
- `InsufficientFundsException` when a withdrawal or transfer exceeds the available funds.
- Per-account transaction history with date, type, amount, and resulting balance.
- Console menu to open accounts, deposit, withdraw, transfer, and print statements.
- JUnit 5 tests for account operations and transfer behavior.

Money values use `BigDecimal`. Deposit, withdrawal, and transfer amounts must be greater than zero. Savings account opening balances must meet the specified minimum balance.

## Requirements

- JDK 17 or newer
- Maven 3.6 or newer

## Run the tests

From the project directory:

```shell
mvn test
```

## Run the application

Compile the project and start the console menu:

```shell
mvn compile
java -cp target/classes com.bank.Main
```

Choose a menu option by entering its number. For a savings account, enter the annual interest rate as a decimal (for example, `0.03` for 3%).

## Project layout

```text
src/
  main/java/com/bank/   Application and account classes
  test/java/com/bank/   JUnit tests
pom.xml                 Maven configuration
```
