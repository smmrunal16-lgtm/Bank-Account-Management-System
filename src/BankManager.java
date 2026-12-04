import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Banking service, collection manager and local CSV persistence layer. */
public class BankManager {
    private final Map<String, BankAccount> accounts = new HashMap<String, BankAccount>();
    private final Set<String> accountNumbers = new HashSet<String>();
    private final List<Transaction> transactions = new ArrayList<Transaction>();
    private final Path dataDirectory = Paths.get("data");
    private final Path accountsFile = dataDirectory.resolve("accounts.csv");
    private final Path transactionsFile = dataDirectory.resolve("transactions.csv");
    private long nextAccountNumber = 1001L;
    private long nextTransactionNumber = 1L;

    public BankManager() {
        loadData();
    }

    public BankAccount createAccount(String holder, String type, BigDecimal openingBalance) {
        String number = String.valueOf(nextAccountNumber++);
        BankAccount account = new BankAccount(number, holder, type, openingBalance);
        accounts.put(number, account);
        accountNumbers.add(number);
        record("ACCOUNT_OPENED", "-", number, openingBalance);
        saveData();
        return account;
    }

    public BankAccount findAccount(String number) {
        BankAccount account = accounts.get(number);
        if (account == null) throw new IllegalArgumentException("Account not found.");
        return account;
    }

    public void deposit(String number, BigDecimal amount) {
        BankAccount account = findAccount(number);
        account.deposit(amount);
        record("DEPOSIT", "-", number, amount);
        saveData();
    }

    public void withdraw(String number, BigDecimal amount) {
        BankAccount account = findAccount(number);
        account.withdraw(amount);
        record("WITHDRAWAL", number, "-", amount);
        saveData();
    }

    public void transfer(String from, String to, BigDecimal amount) {
        if (from.equals(to)) throw new IllegalArgumentException("Source and destination must differ.");
        BankAccount sender = findAccount(from);
        BankAccount receiver = findAccount(to);
        if (receiver.isFrozen()) throw new IllegalArgumentException("Destination account is frozen.");
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || amount.scale() > 2)
            throw new IllegalArgumentException("Enter a positive amount with at most two decimal places.");
        sender.debit(amount);
        receiver.credit(amount);
        record("TRANSFER", from, to, amount);
        saveData();
    }

    public void setFrozen(String number, boolean frozen) {
        BankAccount account = findAccount(number);
        if (frozen) account.freeze(); else account.unfreeze();
        record(frozen ? "ACCOUNT_FROZEN" : "ACCOUNT_UNFROZEN", number, number, BigDecimal.ZERO);
        saveData();
    }

    public List<BankAccount> getAllAccounts() {
        List<BankAccount> result = new ArrayList<BankAccount>(accounts.values());
        Collections.sort(result, new Comparator<BankAccount>() {
            public int compare(BankAccount a, BankAccount b) {
                return a.getAccountNumber().compareTo(b.getAccountNumber());
            }
        });
        return Collections.unmodifiableList(result);
    }

    public List<Transaction> getTransactionsFor(String accountNumber) {
        findAccount(accountNumber);
        List<Transaction> result = new ArrayList<Transaction>();
        for (Transaction t : transactions) {
            if (accountNumber.equals(t.getFromAccount()) || accountNumber.equals(t.getToAccount()))
                result.add(t);
        }
        Collections.reverse(result);
        return result;
    }

    private void record(String type, String from, String to, BigDecimal amount) {
        Transaction t = new Transaction(String.format("TXN%06d", nextTransactionNumber++),
                LocalDateTime.now(), type, from, to, amount.setScale(2, BigDecimal.ROUND_HALF_UP));
        transactions.add(t);
    }

    private void loadData() {
        try {
            Files.createDirectories(dataDirectory);
            if (Files.exists(accountsFile)) {
                BufferedReader reader = Files.newBufferedReader(accountsFile, StandardCharsets.UTF_8);
                try {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] p = line.split("\\|", -1);
                        if (p.length != 7 || "accountNumber".equals(p[0])) continue;
                        String holder = new String(Base64.getDecoder().decode(p[1]), StandardCharsets.UTF_8);
                        BankAccount account = new BankAccount(p[0], holder, p[2], new BigDecimal(p[3]));
                        account.restoreState(new BigDecimal(p[3]), Boolean.parseBoolean(p[4]),
                                new BigDecimal(p[5]), java.time.LocalDate.parse(p[6]));
                        accounts.put(p[0], account);
                        accountNumbers.add(p[0]);
                        nextAccountNumber = Math.max(nextAccountNumber, Long.parseLong(p[0]) + 1);
                    }
                } finally { reader.close(); }
            }
            if (Files.exists(transactionsFile)) {
                BufferedReader reader = Files.newBufferedReader(transactionsFile, StandardCharsets.UTF_8);
                try {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String[] p = line.split("\\|", -1);
                        if (p.length != 6 || "transactionId".equals(p[0])) continue;
                        Transaction t = new Transaction(p[0], LocalDateTime.parse(p[1]), p[2],
                                p[3], p[4], new BigDecimal(p[5]));
                        transactions.add(t);
                        String digits = p[0].replaceAll("\\D", "");
                        if (!digits.isEmpty()) nextTransactionNumber =
                                Math.max(nextTransactionNumber, Long.parseLong(digits) + 1);
                    }
                } finally { reader.close(); }
            }
        } catch (IOException | RuntimeException ex) {
            throw new IllegalStateException("Could not load local bank data: " + ex.getMessage(), ex);
        }
    }

    private void saveData() {
        try {
            Files.createDirectories(dataDirectory);
            BufferedWriter accountWriter = Files.newBufferedWriter(accountsFile, StandardCharsets.UTF_8);
            try {
                accountWriter.write("accountNumber|holderBase64|type|balance|frozen|withdrawnToday|withdrawalDate");
                accountWriter.newLine();
                for (BankAccount a : accounts.values()) {
                    String holder = Base64.getEncoder().encodeToString(
                            a.getAccountHolder().getBytes(StandardCharsets.UTF_8));
                    accountWriter.write(a.getAccountNumber() + "|" + holder + "|" + a.getAccountType()
                            + "|" + a.getBalance().toPlainString() + "|" + a.isFrozen()
                            + "|" + a.getWithdrawnToday().toPlainString() + "|" + a.getWithdrawalDate());
                    accountWriter.newLine();
                }
            } finally { accountWriter.close(); }

            BufferedWriter transactionWriter = Files.newBufferedWriter(transactionsFile, StandardCharsets.UTF_8);
            try {
                transactionWriter.write("transactionId|timestamp|type|from|to|amount");
                transactionWriter.newLine();
                for (Transaction t : transactions) {
                    transactionWriter.write(t.getTransactionId() + "|" + t.getTimestamp() + "|"
                            + t.getType() + "|" + t.getFromAccount() + "|" + t.getToAccount()
                            + "|" + t.getAmount().toPlainString());
                    transactionWriter.newLine();
                }
            } finally { transactionWriter.close(); }
        } catch (IOException ex) {
            throw new IllegalStateException("Could not save local bank data: " + ex.getMessage(), ex);
        }
    }
}
