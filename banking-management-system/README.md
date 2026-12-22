# Banking Management System

A complete, menu-driven **Banking Management System** written in **Java** using
Object-Oriented Programming and file handling. Create accounts, deposit and
withdraw money, transfer funds between accounts, calculate interest, and close
accounts — with all data saved to a file, so your accounts are still there the
next time you run the program.

## Features

- **Create Account** — Savings or Current account with an opening balance
  (account numbers are assigned automatically, starting from 1001)
- **View Account** — see one account's number, holder name, type and balance
- **Deposit Money** — add funds to an account
- **Withdraw Money** — withdraw funds, with an insufficient-balance check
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

## How Data Is Stored

Accounts are stored in `accounts.txt` in the same folder, one account per line:

```
1001|Suprit Gupta|Savings|13000.00
```

The file is loaded when the program starts and rewritten after every change,
so no data is lost when you exit.

## Tech Used

- **Java** — core language, no external dependencies
- **OOP** — `Account` class (account number, holder name, balance, account
  type) and `Bank` class (manages all accounts and the menu operations)
- **File handling** — `BufferedReader` / `BufferedWriter` for persistence

## Author

**Suprit Gupta** — B.Tech Computer Science Engineering, Galgotias University (2026)

- Portfolio: https://supritx.github.io/suprit-protfolio/
- GitHub: https://github.com/SupritX
