<<<<<<< HEAD
# Digital Wallet & Payment System

A Java 17 command-line wallet application demonstrating object-oriented
programming and basic payment operations. Money values use `BigDecimal`.

## Project layout

```text
Digital Wallet/
├── pom.xml
├── README.md
└── src/
    ├── Main.java
    ├── ConsoleUI.java
    ├── wallet and payment classes
    └── *Test.java
```

All Java files use the default package and are directly inside `src`. The
existing JUnit tests are kept there as well; Maven compiles them in its test
phase and excludes them from the application compilation.

## Features

- Start with an empty system and create users with automatically generated IDs.
- Create personal and merchant wallets for registered users with automatically
  generated IDs.
- View registered users and created wallets.
- View wallet details and balances.
- Deposit, withdraw, and transfer money through `PaymentProcessor`.
- Enforce wallet validation, merchant fees, personal-wallet daily limits, and
  transaction recording in the existing wallet and processor classes.
- View a wallet's transaction history.

Wallets and users remain available in memory while the application is running.
No demonstration users or wallets are created at startup.

## Main class responsibilities

| Class | Responsibility |
|---|---|
| `Main` | Starts the application by creating `ConsoleUI`. |
| `ConsoleUI` | Displays the menu, reads input, and reports operation results. |
| `User` | Stores a user's details and registered wallets. |
| `WalletAccount` | Abstract parent class for shared wallet state and history. |
| `PersonalWallet` | Applies personal wallet daily limits. |
| `MerchantWallet` | Calculates merchant fees. |
| `PaymentProcessor` | Coordinates deposits, withdrawals, and transfers. |
| `Transaction` | Stores the details of a recorded operation. |
| `Transactable` | Defines wallet deposit and withdrawal operations. |
| `MoneyUtils` | Validates, rounds, calculates, and formats money. |
| `AccountType` | Lists the supported wallet types. |
| `TransactionType` | Lists the supported transaction types. |
| `TransactionStatus` | Lists transaction statuses. |
| `InvalidAmountException` | Reports invalid money amounts. |
| `InsufficientFundsException` | Reports debits a wallet cannot cover. |
| `DailyLimitExceededException` | Reports personal wallet daily-limit violations. |

Wallet classes retain the existing encapsulation, inheritance, overriding, and
polymorphic behavior. `User` aggregates wallet references, while each wallet
controls its own transaction history.

## Commands

Run the existing test suite:

```powershell
mvn test
```

Compile the application:

```powershell
mvn compile
```

Run the console application from the project root:

```powershell
mvn exec:java
```
=======
# OOP-PROJECT-Digital-wallet
>>>>>>> 709ebffcdd64480873e1dedcc7ff9a5e7394f284
