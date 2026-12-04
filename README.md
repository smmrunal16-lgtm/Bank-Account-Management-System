# Bank Account Management System

A menu-driven console application for managing bank accounts with Java Collections. It demonstrates account creation, deposits, withdrawals, balance enquiries, and account listing.

## Features

- Create accounts with automatically generated account numbers.
- Deposit money into an existing account.
- Withdraw money with insufficient-balance validation.
- View an account's details and current balance.
- Display all created accounts.
- Validate empty names, unknown account numbers, invalid amounts, and non-positive transactions.
- Use `BigDecimal` for safer monetary calculations.

## Collections and Concepts

| Java type | Purpose |
|---|---|
| `HashMap<String, BankAccount>` | Stores accounts by account number for efficient lookup. |
| `HashSet<String>` | Tracks unique account numbers. |
| `ArrayList<BankAccount>` | Creates a list snapshot for displaying accounts. |
| Encapsulation | Keeps account fields private and changes balance through validated methods. |

## Project Structure

```text
Bank-Account-Management-System/
├── src/
│   ├── BankAccount.java
│   ├── BankManager.java
│   └── Main.java
├── .gitignore
└── README.md
```

## Requirements

- JDK 8 or later
- Terminal or command prompt

## Run the Project

Clone the repository:

```bash
git clone https://github.com/smmrunal16-lgtm/Bank-Account-Management-System.git
cd Bank-Account-Management-System
```

Compile the source files:

```bash
javac -d out src/*.java
```

Run the application:

```bash
java -cp out Main
```

## Menu

1. Create Account
2. Deposit Money
3. Withdraw Money
4. View Balance
5. View All Accounts
6. Exit

## Security and Data Handling Notes

This is an educational, in-memory demonstration. Account data is lost when the program exits. It does not connect to a real bank, persist customer records, authenticate users, encrypt data, or process real payments. A production banking system would require secure authentication, authorization, encrypted transport and storage, audit logs, persistent transactional storage, and additional controls.

## Learning Outcomes

- Apply Java Collections to a practical problem.
- Understand key-value storage and uniqueness checks.
- Use object-oriented programming and encapsulation.
- Validate user input and handle transaction errors.
- Use `BigDecimal` for monetary values.

## License

This project is available under the MIT License.
