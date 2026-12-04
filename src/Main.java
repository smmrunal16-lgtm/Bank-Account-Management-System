import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final BankManager bank = new BankManager();

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("       NEXTGEN BANK ACCOUNT MANAGEMENT");
        System.out.println("==============================================");
        boolean running = true;
        while (running) {
            showMenu();
            int choice = readInt("Select option: ");
            try {
                switch (choice) {
                    case 1: createAccount(); break;
                    case 2: deposit(); break;
                    case 3: withdraw(); break;
                    case 4: viewBalance(); break;
                    case 5: viewAllAccounts(); break;
                    case 6: transfer(); break;
                    case 7: miniStatement(); break;
                    case 8: changeAccountStatus(); break;
                    case 9:
                        System.out.println("Saved locally. Goodbye!");
                        running = false;
                        break;
                    default: System.out.println("Choose an option from 1 to 9.");
                }
            } catch (IllegalArgumentException | IllegalStateException ex) {
                System.out.println("Operation failed: " + ex.getMessage());
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void showMenu() {
        System.out.println("\n1. Open Account");
        System.out.println("2. Deposit Money");
        System.out.println("3. Withdraw Money");
        System.out.println("4. Check Balance");
        System.out.println("5. View All Accounts");
        System.out.println("6. Transfer Funds");
        System.out.println("7. Mini Statement");
        System.out.println("8. Freeze / Unfreeze Account");
        System.out.println("9. Save and Exit");
    }

    private static void createAccount() {
        System.out.print("Account holder name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Account type (SAVINGS/CURRENT): ");
        String type = scanner.nextLine().trim().toUpperCase();
        BankAccount account = bank.createAccount(name, type, readAmount("Opening balance (Rs.): "));
        System.out.println("Account created. Account number: " + account.getAccountNumber());
    }

    private static void deposit() {
        String number = readAccountNumber();
        bank.deposit(number, readAmount("Deposit amount (Rs.): "));
        System.out.println("Deposit successful. New balance: Rs. " + bank.findAccount(number).getBalance());
    }

    private static void withdraw() {
        String number = readAccountNumber();
        bank.withdraw(number, readAmount("Withdrawal amount (Rs.): "));
        System.out.println("Withdrawal successful. New balance: Rs. " + bank.findAccount(number).getBalance());
    }

    private static void viewBalance() {
        System.out.println(bank.findAccount(readAccountNumber()));
    }

    private static void viewAllAccounts() {
        List<BankAccount> accounts = bank.getAllAccounts();
        if (accounts.isEmpty()) {
            System.out.println("No accounts found.");
            return;
        }
        for (BankAccount account : accounts) System.out.println(account);
    }

    private static void transfer() {
        String from = readAccountNumber();
        System.out.print("Destination account number: ");
        String to = scanner.nextLine().trim();
        bank.transfer(from, to, readAmount("Transfer amount (Rs.): "));
        System.out.println("Transfer completed successfully.");
    }

    private static void miniStatement() {
        String number = readAccountNumber();
        List<Transaction> history = bank.getTransactionsFor(number);
        if (history.isEmpty()) {
            System.out.println("No transactions found.");
            return;
        }
        System.out.println("\n--- MINI STATEMENT (latest first) ---");
        int count = Math.min(10, history.size());
        for (int i = 0; i < count; i++) System.out.println(history.get(i));
    }

    private static void changeAccountStatus() {
        String number = readAccountNumber();
        System.out.print("Type FREEZE or UNFREEZE: ");
        String action = scanner.nextLine().trim().toUpperCase();
        if ("FREEZE".equals(action)) bank.setFrozen(number, true);
        else if ("UNFREEZE".equals(action)) bank.setFrozen(number, false);
        else throw new IllegalArgumentException("Enter FREEZE or UNFREEZE.");
        System.out.println("Account status updated.");
    }

    private static String readAccountNumber() {
        System.out.print("Account number: ");
        String number = scanner.nextLine().trim();
        if (number.isEmpty()) throw new IllegalArgumentException("Account number is required.");
        return number;
    }

    private static BigDecimal readAmount(String prompt) {
        System.out.print(prompt);
        try {
            return new BigDecimal(scanner.nextLine().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid amount.");
        }
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException ex) {
            return -1;
        }
    }
}
