import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final BankManager bank = new BankManager();

    public static void main(String[] args) {
        boolean running = true;
        System.out.println("==================================");
        System.out.println("     BANK ACCOUNT MANAGEMENT");
        System.out.println("==================================");

        while (running) {
            showMenu();
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1:
                        createAccount();
                        break;
                    case 2:
                        deposit();
                        break;
                    case 3:
                        withdraw();
                        break;
                    case 4:
                        viewBalance();
                        break;
                    case 5:
                        viewAllAccounts();
                        break;
                    case 6:
                        running = false;
                        System.out.println("Thank you for using the banking system.");
                        break;
                    default:
                        System.out.println("Please choose a number from 1 to 6.");
                }
            } catch (IllegalArgumentException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n1. Create Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. View Balance");
        System.out.println("5. View All Accounts");
        System.out.println("6. Exit");
    }

    private static void createAccount() {
        System.out.print("Enter account holder name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        BigDecimal openingBalance = readAmount("Enter opening balance (Rs.): ");
        BankAccount account = bank.createAccount(name, openingBalance);
        System.out.println("Account created successfully!");
        System.out.println("Your account number is: " + account.getAccountNumber());
    }

    private static void deposit() {
        String accountNumber = readAccountNumber();
        BigDecimal amount = readAmount("Enter deposit amount (Rs.): ");
        bank.deposit(accountNumber, amount);
        System.out.println("Deposit successful. Updated balance: Rs. "
                + bank.findAccount(accountNumber).getBalance().toPlainString());
    }

    private static void withdraw() {
        String accountNumber = readAccountNumber();
        BigDecimal amount = readAmount("Enter withdrawal amount (Rs.): ");
        bank.withdraw(accountNumber, amount);
        System.out.println("Withdrawal successful. Updated balance: Rs. "
                + bank.findAccount(accountNumber).getBalance().toPlainString());
    }

    private static void viewBalance() {
        BankAccount account = bank.findAccount(readAccountNumber());
        System.out.println(account);
    }

    private static void viewAllAccounts() {
        List<BankAccount> allAccounts = bank.getAllAccounts();
        if (allAccounts.isEmpty()) {
            System.out.println("No accounts have been created yet.");
            return;
        }
        System.out.println("\n--- ACCOUNT LIST ---");
        for (BankAccount account : allAccounts) {
            System.out.println(account);
        }
    }

    private static String readAccountNumber() {
        System.out.print("Enter account number: ");
        String accountNumber = scanner.nextLine().trim();
        if (accountNumber.isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be empty.");
        }
        return accountNumber;
    }

    private static BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return new BigDecimal(input);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Please enter a valid numeric amount.");
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}
