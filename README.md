# NextGen Bank Account Management System

An advanced, menu-driven banking simulation built with Java Collections. It models common retail-banking workflows while remaining suitable for a student project.

## Features

- Create Savings and Current accounts with unique account numbers.
- Deposit, withdraw and transfer funds between accounts.
- Check balances and view all accounts.
- View the latest 10 transactions in a mini statement.
- Freeze and unfreeze accounts.
- Validate amounts, prevent overdrafts and enforce a demo daily withdrawal limit of Rs. 25,000.
- Record transaction IDs and timestamps.
- Save accounts and transaction history locally in CSV files; reload them on the next run.
- Use `BigDecimal` for monetary calculations.

## Collections and Design

| Java type | Purpose |
|---|---|
| `HashMap<String, BankAccount>` | Fast account lookup by account number |
| `HashSet<String>` | Tracks unique account numbers |
| `ArrayList<Transaction>` | Maintains transaction history |
| `Collections.unmodifiableList` | Returns read-only list views |
| `BigDecimal` | Avoids binary floating-point money calculations |

## Project Structure

```text
Bank-Account-Management-System/
├── src/
│   ├── BankAccount.java
│   ├── BankManager.java
│   ├── Transaction.java
│   └── Main.java
├── data/                  # Created automatically at runtime
│   ├── accounts.csv
│   └── transactions.csv
├── .gitignore
└── README.md
```

## Requirements

- JDK 8 or later
- Terminal / command prompt

## Run

```bash
git clone https://github.com/smmrunal16-lgtm/Bank-Account-Management-System.git
cd Bank-Account-Management-System
javac -d out src/*.java
java -cp out Main
```

## Menu

1. Open Account
2. Deposit Money
3. Withdraw Money
4. Check Balance
5. View All Accounts
6. Transfer Funds
7. Mini Statement
8. Freeze / Unfreeze Account
9. Save and Exit

## Local Data

The application creates a `data` directory and stores account and transaction records in CSV files. These files are local demo data, not encrypted banking records. Back them up if you want to preserve test data. Do not enter real customer information.

## Important Security Disclaimer

This is an educational simulation, not production banking software. It has no real user authentication, PIN/OTP verification, encryption, role-based authorization, database transactions, regulatory controls, or integration with a bank/payment network. The freeze/unfreeze option is an administrative demonstration, not an authenticated customer security feature. A production system needs a secure backend, encrypted storage and transport, audited access controls, database transactions, fraud monitoring, key management, and independent security testing.

## Learning Outcomes

- Apply Java Collections to a realistic domain problem.
- Design encapsulated account and transaction models.
- Implement transfer validation and transaction logging.
- Work with dates, timestamps and precise monetary values.
- Persist and reload local application data.

## License

MIT
