// Banking Management System
// Author: Suprit Gupta
// Language: Java, Object-Oriented Programming
// Features: account management, deposits, withdrawals, transfers,
//           interest calculation, file handling (data persists in
//           accounts.txt), menu-driven console interface.
//
// OOP concepts used in this file:
//   1. Encapsulation  - Account keeps its fields private and exposes
//                        them only through getters (and controlled
//                        deposit/withdraw methods).
//   2. Abstraction    - Account is an abstract class: it defines WHAT
//                        every account must do (withdraw, annualInterest,
//                        getAccountType) without saying HOW; the details
//                        live in the subclasses.
//   3. Inheritance    - SavingsAccount and CurrentAccount extend Account
//                        and reuse its fields, constructor, deposit(),
//                        display() and file format.
//   4. Polymorphism   - Bank stores every account as an Account
//                        (List<Account>) and calls account.withdraw() /
//                        account.annualInterest(); Java runs the version
//                        belonging to the real account type at runtime.
//
// Compile: javac Main.java
// Run:     java Main

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

// ---------------------------------------------------------------------------
// ABSTRACTION + ENCAPSULATION
// ---------------------------------------------------------------------------
/**
 * Abstract base class for every bank account.
 *
 * ABSTRACTION: this class declares the behaviour every account must have
 * (withdraw, annualInterest, getAccountType) as abstract methods - it does
 * not implement them, because Savings and Current accounts behave
 * differently. Code that uses an account only needs to know this contract.
 *
 * ENCAPSULATION: all fields are private. Outside code can read them only
 * through getters, and can change the balance only through deposit() /
 * withdraw(), so the balance can never be set to an invalid value directly.
 */
abstract class Account {
    private final int accountNumber;
    private final String holderName;
    private double balance;

    protected Account(int accountNumber, String holderName, double balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.balance = balance;
    }

    // -- Encapsulation: read-only access to the private fields -------------
    public int getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public double getBalance() { return balance; }

    /** Subclasses use this to change the balance in a controlled way. */
    protected void setBalance(double balance) { this.balance = balance; }

    /** Shared behaviour: every account type deposits the same way. */
    public boolean deposit(double amount) {
        if (amount <= 0) return false;
        balance += amount;
        return true;
    }

    // -- Abstraction: each account type defines these for itself -----------
    /** The account type name, e.g. "Savings" or "Current". */
    public abstract String getAccountType();

    /** Withdrawal rule differs per account type (see subclasses). */
    public abstract boolean withdraw(double amount);

    /** Interest earned in one year, in rupees. */
    public abstract double annualInterest();

    /** The interest rate used by this account type, in percent per year. */
    public abstract double getInterestRate();

    public void addInterest() {
        balance += annualInterest();
    }

    public void display() {
        System.out.println("\n----------------------------------------");
        System.out.println("Account No.  : " + accountNumber);
        System.out.println("Holder Name  : " + holderName);
        System.out.println("Account Type : " + getAccountType());
        System.out.printf("Balance      : Rs. %.2f%n", balance);
        System.out.println("----------------------------------------");
    }

    /** One line in the data file: number|holder|type|balance */
    public String serialize() {
        return accountNumber + "|" + holderName + "|" + getAccountType()
                + "|" + String.format("%.2f", balance);
    }

    /**
     * Parses one data-file line and builds the right subclass
     * (Polymorphism: the returned object is an Account, but at runtime
     * it is a SavingsAccount or a CurrentAccount).
     * Returns null if the line is corrupt.
     */
    public static Account deserialize(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) return null;
        try {
            int number = Integer.parseInt(parts[0].trim());
            double balance = Double.parseDouble(parts[3].trim());
            if (number <= 0 || parts[1].trim().isEmpty()
                    || parts[2].trim().isEmpty()) {
                return null;
            }
            String type = parts[2].trim();
            if (type.equalsIgnoreCase("Savings")) {
                return new SavingsAccount(number, parts[1].trim(), balance);
            }
            if (type.equalsIgnoreCase("Current")) {
                return new CurrentAccount(number, parts[1].trim(), balance);
            }
            return null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}

// ---------------------------------------------------------------------------
// INHERITANCE + POLYMORPHISM
// ---------------------------------------------------------------------------
/**
 * INHERITANCE: SavingsAccount extends Account, so it inherits the private
 * fields, the getters, deposit(), display() and serialize() without
 * rewriting them.
 *
 * POLYMORPHISM: it OVERRIDES withdraw(), annualInterest() and
 * getAccountType() with Savings rules - 4% interest per year, and the
 * balance may never go below zero.
 */
class SavingsAccount extends Account {
    public static final double INTEREST_RATE = 4.0; // 4% per annum

    public SavingsAccount(int accountNumber, String holderName,
                          double balance) {
        super(accountNumber, holderName, balance);
    }

    @Override
    public String getAccountType() { return "Savings"; }

    @Override
    public double getInterestRate() { return INTEREST_RATE; }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || getBalance() - amount < 0) return false;
        setBalance(getBalance() - amount);
        return true;
    }

    @Override
    public double annualInterest() {
        return getBalance() * INTEREST_RATE / 100.0;
    }
}

/**
 * INHERITANCE: CurrentAccount also extends Account and reuses everything
 * in the base class.
 *
 * POLYMORPHISM: it OVERRIDES the same methods with Current-account rules
 * - 0% interest, but an overdraft of up to Rs. 5,000 is allowed, so the
 * balance may go down to -5000. The same call, account.withdraw(amount),
 * behaves differently depending on the real account type.
 */
class CurrentAccount extends Account {
    public static final double INTEREST_RATE = 0.0;
    public static final double OVERDRAFT_LIMIT = 5000.0;

    public CurrentAccount(int accountNumber, String holderName,
                          double balance) {
        super(accountNumber, holderName, balance);
    }

    @Override
    public String getAccountType() { return "Current"; }

    @Override
    public double getInterestRate() { return INTEREST_RATE; }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || getBalance() - amount < -OVERDRAFT_LIMIT) {
            return false;
        }
        setBalance(getBalance() - amount);
        return true;
    }

    @Override
    public double annualInterest() { return 0.0; }
}

/** Owns all accounts and the data file (file handling lives here). */
class Bank {
    private static final String DATA_FILE = "accounts.txt";
    private final List<Account> accounts = new ArrayList<>();
    private final Scanner scanner;

    public Bank(Scanner scanner) {
        this.scanner = scanner;
        loadFromFile();
    }

    public void createAccount() {
        String name = readLine("Enter account holder name: ");
        String type;
        while (true) {
            type = readLine("Enter account type (Savings / Current): ");
            if (type.equalsIgnoreCase("Savings")
                    || type.equalsIgnoreCase("Current")) {
                break;
            }
            System.out.println("Account type must be Savings or Current.");
        }
        double opening = readNonNegativeAmount("Enter opening balance (Rs.): ");
        int number = nextAccountNumber();
        // Polymorphism: the new object is stored as an Account, but at
        // runtime it is a SavingsAccount or a CurrentAccount.
        Account account;
        if (type.equalsIgnoreCase("Savings")) {
            account = new SavingsAccount(number, name, opening);
        } else {
            account = new CurrentAccount(number, name, opening);
        }
        accounts.add(account);
        saveToFile();
        System.out.println("\nAccount created successfully!");
        System.out.println("Your account number is: " + number);
    }

    public void viewAccount() {
        Account account = findAccount(readInt("Enter account number: "));
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        account.display();
    }

    public void deposit() {
        Account account = findAccount(readInt("Enter account number: "));
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        double amount = readAmount("Enter amount to deposit (Rs.): ");
        account.deposit(amount);
        saveToFile();
        System.out.printf("Rs. %.2f deposited successfully.%n", amount);
        System.out.printf("New balance: Rs. %.2f%n", account.getBalance());
    }

    public void withdraw() {
        Account account = findAccount(readInt("Enter account number: "));
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        double amount = readAmount("Enter amount to withdraw (Rs.): ");
        // Polymorphism: this calls SavingsAccount.withdraw() or
        // CurrentAccount.withdraw() depending on the real account type.
        if (!account.withdraw(amount)) {
            if (account instanceof CurrentAccount) {
                System.out.println("Withdrawal failed: overdraft limit is "
                        + "Rs. " + (int) CurrentAccount.OVERDRAFT_LIMIT + ".");
            } else {
                System.out.println("Withdrawal failed: insufficient balance.");
            }
            System.out.printf("Current balance: Rs. %.2f%n",
                              account.getBalance());
            return;
        }
        saveToFile();
        System.out.printf("Rs. %.2f withdrawn successfully.%n", amount);
        System.out.printf("New balance: Rs. %.2f%n", account.getBalance());
    }

    public void transfer() {
        Account from = findAccount(readInt("Enter sender account number: "));
        if (from == null) {
            System.out.println("Sender account not found.");
            return;
        }
        Account to = findAccount(readInt("Enter receiver account number: "));
        if (to == null) {
            System.out.println("Receiver account not found.");
            return;
        }
        if (from.getAccountNumber() == to.getAccountNumber()) {
            System.out.println("Cannot transfer to the same account.");
            return;
        }
        double amount = readAmount("Enter amount to transfer (Rs.): ");
        if (!from.withdraw(amount)) {
            System.out.println("Transfer failed: insufficient balance in "
                    + "sender account.");
            return;
        }
        to.deposit(amount);
        saveToFile();
        System.out.printf("Rs. %.2f transferred from account %d to account %d.%n",
                amount, from.getAccountNumber(), to.getAccountNumber());
    }

    public void calculateInterest() {
        Account account = findAccount(readInt("Enter account number: "));
        if (account == null) {
            System.out.println("Account not found.");
            return;
        }
        // Polymorphism: annualInterest() runs the Savings (4%) or
        // Current (0%) version depending on the real account type.
        double interest = account.annualInterest();
        System.out.println("\nAccount No. : " + account.getAccountNumber());
        System.out.println("Account Type: " + account.getAccountType());
        System.out.printf("Balance     : Rs. %.2f%n", account.getBalance());
        System.out.printf("Interest    : Rs. %.2f per year (%.1f%% p.a.)%n",
                interest, account.getInterestRate());
        if (interest <= 0) return;
        String answer = readLine("Add this interest to the balance? (y/n): ");
        if (answer.equalsIgnoreCase("y") || answer.equalsIgnoreCase("yes")) {
            account.addInterest();
            saveToFile();
            System.out.printf("Interest added. New balance: Rs. %.2f%n",
                              account.getBalance());
        }
    }

    public void listAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        System.out.println("\n========== ALL ACCOUNTS (" + accounts.size()
                + ") ==========");
        System.out.printf("%-12s %-25s %-10s %s%n",
                "Acc No.", "Holder", "Type", "Balance (Rs.)");
        System.out.println("------------------------------------------------------------");
        for (Account account : accounts) {
            System.out.printf("%-12d %-25s %-10s %.2f%n",
                    account.getAccountNumber(), account.getHolderName(),
                    account.getAccountType(), account.getBalance());
        }
    }

    public void closeAccount() {
        int number = readInt("Enter account number to close: ");
        for (int i = 0; i < accounts.size(); i++) {
            if (accounts.get(i).getAccountNumber() == number) {
                System.out.println("Closing account " + number + " ("
                        + accounts.get(i).getHolderName() + ").");
                accounts.remove(i);
                saveToFile();
                System.out.println("Account closed successfully.");
                return;
            }
        }
        System.out.println("Account not found.");
    }

    // -- helpers -----------------------------------------------------------

    private Account findAccount(int number) {
        for (Account account : accounts) {
            if (account.getAccountNumber() == number) return account;
        }
        return null;
    }

    private int nextAccountNumber() {
        int max = 1000; // first account is 1001
        for (Account account : accounts) {
            max = Math.max(max, account.getAccountNumber());
        }
        return max + 1;
    }

    /** File handling: load all accounts at startup, save after every change. */
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return; // first run: no data file yet
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                Account account = Account.deserialize(line);
                if (account != null) accounts.add(account);
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read " + DATA_FILE
                    + " (" + e.getMessage() + ").");
        }
    }

    private void saveToFile() {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(DATA_FILE))) {
            for (Account account : accounts) {
                writer.write(account.serialize());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Warning: could not save data to " + DATA_FILE
                    + " (" + e.getMessage() + ").");
        }
    }

    // -- input validation --------------------------------------------------

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    private double readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value > 0) return value;
            } catch (NumberFormatException ignored) {
                // fall through to the error message
            }
            System.out.println("Invalid amount. Please enter a positive number.");
        }
    }

    private double readNonNegativeAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value >= 0) return value;
            } catch (NumberFormatException ignored) {
                // fall through to the error message
            }
            System.out.println("Invalid amount. Opening balance cannot be negative.");
        }
    }

    private String readLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (!line.isEmpty()) return line;
            System.out.println("This field cannot be empty. Please try again.");
        }
    }
}

/** Entry point: the menu-driven console interface. */
public class Main {
    public static final double SAVINGS_INTEREST_RATE = 4.0; // 4% per annum

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Bank bank = new Bank(scanner);
        System.out.println("Welcome to the Banking Management System!");

        while (true) {
            showMenu();
            int choice = readChoice(scanner, 1, 9);
            switch (choice) {
                case 1: bank.createAccount(); break;
                case 2: bank.viewAccount(); break;
                case 3: bank.deposit(); break;
                case 4: bank.withdraw(); break;
                case 5: bank.transfer(); break;
                case 6: bank.calculateInterest(); break;
                case 7: bank.listAccounts(); break;
                case 8: bank.closeAccount(); break;
                case 9:
                    System.out.println("Thank you for using the Banking "
                            + "Management System. Goodbye!");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }

    private static void showMenu() {
        System.out.println("\n========== BANKING MANAGEMENT SYSTEM ==========");
        System.out.println("1. Create Account");
        System.out.println("2. View Account");
        System.out.println("3. Deposit Money");
        System.out.println("4. Withdraw Money");
        System.out.println("5. Transfer Money");
        System.out.println("6. Calculate Interest");
        System.out.println("7. List All Accounts");
        System.out.println("8. Close Account");
        System.out.println("9. Exit");
        System.out.println("===============================================");
    }

    private static int readChoice(Scanner scanner, int min, int max) {
        while (true) {
            System.out.print("Enter your choice: ");
            String line = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(line);
                if (choice >= min && choice <= max) return choice;
                System.out.println("Please choose a number between "
                        + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
}
