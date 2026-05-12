# Bank Account System

A Java application modeling a small banking system. Demonstrates object-oriented design, SOLID principles, exception handling, transactional safety, and unit testing with JUnit 5.

## Highlights

- **Polymorphic account hierarchy**: abstract `Account` base with `SavingsAccount` (accrues interest) and `CheckingAccount` (supports overdraft)
- **`BigDecimal` for all money**: avoids floating-point rounding errors that plague naive money handling
- **Custom typed exceptions**: `InsufficientFundsException`, `InvalidAmountException`, `AccountNotFoundException` — callers can react meaningfully to specific failures
- **Atomic transfers**: source-account withdrawal rolls back if the destination deposit fails (covered by a test)
- **Immutable transaction history**: defensive copy / `Collections.unmodifiableList` keeps callers from tampering with the ledger
- **19 JUnit 5 tests** covering account creation, deposits, withdrawals, overdraft, interest, transfers, and rollback semantics

## Tech Stack

Java 17, Maven, JUnit 5

## Design Patterns Applied

| Pattern | Where |
|---------|-------|
| **Template Method** | `Account` defines deposit/withdraw; subclasses override `accrueInterest` |
| **Facade** | `Bank` provides a clean surface over account management and transfers |
| **Value Object** | `Transaction` is immutable and self-describing |

## Quick Start

```bash
git clone https://github.com/hamzag177/bank-account-system.git
cd bank-account-system

# Run the demo
mvn compile exec:java

# Run tests
mvn test
```

## Example Demo Output

```
=== TaskFlow Bank Demo ===

Opened accounts:
  Savings [A3F9B2C1] | Holder: Alice Anderson | Balance: $5000.00
  Checking [E7D4A8F2] | Holder: Bob Brown | Balance: $1500.00

Alice deposits $2,000...
  New balance: $7000.00

Bob withdraws $1,800 (into overdraft)...
  New balance: $-300.00
  Available (incl. overdraft): $200.00

Transferring $500 from Alice to Bob...
  Alice balance: $6500.00
  Bob balance: $200.00

Accruing monthly interest on savings (4.5% annual)...
  Alice balance: $6524.38
```

## Project Structure

```
bank-account-system/
├── pom.xml
├── src/
│   ├── main/java/com/hamzaguled/bank/
│   │   ├── BankDemo.java
│   │   ├── exceptions/
│   │   │   ├── AccountNotFoundException.java
│   │   │   ├── InsufficientFundsException.java
│   │   │   └── InvalidAmountException.java
│   │   ├── model/
│   │   │   ├── Account.java
│   │   │   ├── CheckingAccount.java
│   │   │   ├── SavingsAccount.java
│   │   │   ├── Transaction.java
│   │   │   └── TransactionType.java
│   │   └── service/
│   │       └── Bank.java
│   └── test/java/com/hamzaguled/bank/
│       └── BankTest.java
└── README.md
```

## Design Notes

- **Why abstract `Account` instead of a single `Account` class with a flag?** A single class would force every account to know about every variant (overdraft, interest rate, etc.) and would mix concerns. Polymorphism keeps each subclass focused on its specific rules.
- **Why `BigDecimal` and not `double`?** `0.1 + 0.2 != 0.3` in floating-point. Money math demands exact decimals.
- **Why custom exceptions?** A blanket `RuntimeException` forces callers to parse error messages to know what happened. Typed exceptions let callers handle "insufficient funds" differently from "invalid amount" — both at compile time and at runtime.

## SOLID Applied

- **Single Responsibility**: `Account` handles balance, `Bank` handles the collection, `Transaction` is just a record
- **Open/Closed**: Add a new account type (e.g., `MoneyMarketAccount`) by subclassing `Account` — no existing code needs to change
- **Liskov Substitution**: Any `Account` subclass works wherever `Account` is expected, including in `Bank.transfer`
- **Interface Segregation**: `Account` exposes only what every account needs; type-specific operations like `getOverdraftLimit()` stay on the subclass
- **Dependency Inversion**: `Bank` depends on the `Account` abstraction, not concrete subclasses

---

Built by **Hamza Guled** as part of an independent OOP / Java portfolio.
