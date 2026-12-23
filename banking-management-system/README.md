# Banking Management System

A complete, menu-driven **Banking Management System** built in **Java (OOP)
— Encapsulation, Inheritance, Polymorphism, Abstraction**. Create accounts,
deposit and withdraw money, transfer funds between accounts, calculate
interest, and close accounts — with all data saved to a file, so your
accounts are still there the next time you run the program.

**Try the running web app:** https://supritx.github.io/suprit-protfolio/banking/

## Features

- **Create Account** — Savings or Current account with an opening balance
  (account numbers are assigned automatically, starting from 1001)
- **View Account** — see one account's number, holder name, type and balance
- **Deposit Money** — add funds to an account
- **Withdraw Money** — withdraw funds. Savings accounts cannot go below
  zero; Current accounts allow an overdraft of up to Rs. 5,000
- **Transfer Money** — move funds between two accounts
- **Calculate Interest** — 4% per year on Savings accounts (0% on Current),
  with the option to add the interest to the balance
- **List All Accounts** — a table of every account in the bank
- **Close Account** — remove an account permanently
- **File persistence** — every change is saved to `accounts.txt`, so data
  survives restarts
- **Input validation** — wrong numbers, negative amounts and empty names are
  rejected with a clear message instead of crashing the program

## How to Compile and Run

No external libraries are needed — just a JDK (Java 8 or newer).

```bash
javac Main.java
java Main
```

## Menu

```
========== BANKING MANAGEMENT SYSTEM ==========
1. Create Account
2. View Account
3. Deposit Money
4. Withdraw Money
5. Transfer Money
6. Calculate Interest
7. List All Accounts
8. Close Account
9. Exit
===============================================
```

## Example Usage

```
Welcome to the Banking Management System!

========== BANKING MANAGEMENT SYSTEM ==========
1. Create Account
...
Enter your choice: 1
Enter account holder name: Suprit Gupta
Enter account type (Savings / Current): Savings
Enter opening balance (Rs.): 10000

Account created successfully!
Your account number is: 1001

Enter your choice: 3
Enter account number: 1001
Enter amount to deposit (Rs.): 5000
Rs. 5000.00 deposited successfully.
New balance: Rs. 15000.00

Enter your choice: 4
Enter account number: 1001
Enter amount to withdraw (Rs.): 2000
Rs. 2000.00 withdrawn successfully.
New balance: Rs. 13000.00

Enter your choice: 6
Enter account number: 1001

Account No. : 1001
Balance     : Rs. 13000.00
Interest    : Rs. 520.00 per year (4.0% p.a., Savings only)
```

## OOP Concepts Used

| Concept | Where it appears in `Main.java` |
|---|---|
| **Encapsulation** | `Account` keeps `accountNumber`, `holderName` and `balance` `private`; outside code can read them only through getters (`getAccountNumber()`, `getHolderName()`, `getBalance()`), and can change the balance only through `deposit()` / `withdraw()` |
| **Abstraction** | `Account` is an `abstract` class that declares what every account must do — `withdraw()`, `annualInterest()`, `getAccountType()`, `getInterestRate()` — without implementing them; the details live in the subclasses |
| **Inheritance** | `SavingsAccount extends Account` and `CurrentAccount extends Account`; both reuse the base class fields, constructor, getters, `deposit()`, `display()` and the `accounts.txt` file format |
| **Polymorphism** | `Bank` stores every account as an `Account` in `List<Account>` and calls `account.withdraw()` / `account.annualInterest()`; Java runs the Savings version (4% interest, no overdraft) or the Current version (0% interest, Rs. 5,000 overdraft) depending on the real account type at runtime. `Account.deserialize()` also returns the right subclass for each saved line |

## How Data Is Stored

Accounts are stored in `accounts.txt` in the same folder, one account per line:

```
1001|Suprit Gupta|Savings|13000.00
```

The file is loaded when the program starts and rewritten after every change,
so no data is lost when you exit.

## Tech Used

- **Java** — core language, no external dependencies
- **OOP** — abstract `Account` class with `SavingsAccount` and
  `CurrentAccount` subclasses (Encapsulation, Inheritance, Polymorphism,
  Abstraction); `Bank` class manages all accounts and the menu operations
- **File handling** — `BufferedReader` / `BufferedWriter` for persistence

## Live App

Try the running web version (free, GitHub Pages):
https://supritx.github.io/suprit-protfolio/banking/

## Author

**Suprit Gupta** — B.Tech Computer Science Engineering, Galgotias University (2026)

- Portfolio: https://supritx.github.io/suprit-protfolio/
- GitHub: https://github.com/SupritX
