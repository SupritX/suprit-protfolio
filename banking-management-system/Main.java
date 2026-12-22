// Banking Management System
// Author: Suprit Gupta
// Language: Java, Object-Oriented Programming
// Features: account management, deposits, withdrawals, transfers,
//           interest calculation, file handling (data persists in
//           accounts.txt), menu-driven console interface.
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

/** One bank account: data + behaviour in a single class. */
class Account {
    private final int accountNumber;
    private final String holderName;
    private final String accountType; // "Savings" or "Current"
    private double balance;

    public Account(int accountNumber, String holderName, String accountType,
                   double balance) {
        this.accountNumber = accountNumber;
        this.holderName = holderName;
        this.accountType = accountType;
        this.balance = balance;
    }

    public int getAccountNumber() { return accountNumber; }
    public String getHolderName() { return holderName; }
    public String getAccountType() { return accountType; }
    public double getBalance() { return balance; }

    public boolean deposit(double amount) {
        if (amount <= 0) return false;
        balance += amount;
        return true;
    }

    /** Withdrawal fails (returns false) if the amount is invalid or the
     *  balance would go below zero. */
    public boolean withdraw(double amount) {
        if (amount <= 0 || balance - amount < 0) return false;
        balance -= amount;
        return true;
    }

    /** Interest: 4% per year on Savings accounts, 0% on Current accounts. */
    public double annualInterest() {
        if (accountType.equalsIgnoreCase("Savings")) {
            return balance * Main.SAVINGS_INTEREST_RATE / 100.0;
        }
        return 0.0;
    }

    public void addInterest() {
        balance += annualInterest();
    }

    public void display() {
        System.out.println("\n----------------------------------------");
        System.out.println("Account No.  : " + accountNumber);
        System.out.println("Holder Name  : " + holderName);
        System.out.println("Account Type : " + accountType);
        System.out.printf("Balance      : Rs. %.2f%n", balance);
        System.out.println("----------------------------------------");
    }

    /** One line in the data file: number|holder|type|balance */
    public String serialize() {
        return accountNumber + "|" + holderName + "|" + accountType
                + "|" + String.format("%.2f", balance);
    }

    /** Parses one data-file line; returns null if the line is corrupt. */
    public static Account deserialize(String line) {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 4) return null;
        try {
            int number = Integer.parseInt(parts[0].trim());
            double balance = Double.parseDouble(parts[3].trim());
            if (number <= 0 || balance < 0
                    || parts[1].trim().isEmpty()
                    || parts[2].trim().isEmpty()) {
                return null;
            }
            return new Account(number, parts[1].trim(), parts[2].trim(),
                               balance);
        } catch (NumberFormatException e) {
            return null;
        }
    }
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
            if (type.equalsIgnoreCase("Savings")) {
                type = "Savings";
                break;
            }
            if (type.equalsIgnoreCase("Current")) {
                type = "Current";
                break;
            }
            System.out.println("Account type must be Savings or Current.");
        }
        double opening = readNonNegativeAmount("Enter opening balance (Rs.): ");
        int number = nextAccountNumber();
        accounts.add(new Account(number, name, type, opening));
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
        if (!account.withdraw(amount)) {
            System.out.println("Withdrawal failed: insufficient balance.");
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
        double interest = account.annualInterest();
        System.out.println("\nAccount No. : " + account.getAccountNumber());
        System.out.printf("Balance     : Rs. %.2f%n", account.getBalance());
        System.out.printf("Interest    : Rs. %.2f per year (%.1f%% p.a., Savings only)%n",
                interest, Main.SAVINGS_INTEREST_RATE);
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
