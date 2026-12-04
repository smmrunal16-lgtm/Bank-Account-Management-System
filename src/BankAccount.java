import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Account model with encapsulated balance, status and transaction history. */
public class BankAccount {
    private final String accountNumber;
    private final String accountHolder;
    private final String accountType;
    private BigDecimal balance;
    private boolean frozen;
    private BigDecimal withdrawnToday = new BigDecimal("0.00");
    private LocalDate withdrawalDate = LocalDate.now();
    private final List<Transaction> transactions = new ArrayList<Transaction>();
    private static final BigDecimal DAILY_WITHDRAWAL_LIMIT = new BigDecimal("25000.00");

    public BankAccount(String accountNumber, String accountHolder, String accountType,
                       BigDecimal openingBalance) {
        if (accountNumber == null || accountNumber.trim().isEmpty()
                || accountHolder == null || accountHolder.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number and holder name are required.");
        }
        if (!"SAVINGS".equals(accountType) && !"CURRENT".equals(accountType)) {
            throw new IllegalArgumentException("Choose SAVINGS or CURRENT account.");
        }
        validateNonNegative(openingBalance);
        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder.trim();
        this.accountType = accountType;
        this.balance = money(openingBalance);
    }

    private static BigDecimal money(BigDecimal amount) {
        if (amount == null) throw new IllegalArgumentException("Amount is required.");
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private static void validateNonNegative(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0)
            throw new IllegalArgumentException("Amount cannot be negative.");
        if (amount.scale() > 2)
            throw new IllegalArgumentException("Use at most two decimal places.");
    }

    private static void validatePositive(BigDecimal amount) {
        validateNonNegative(amount);
        if (amount.compareTo(BigDecimal.ZERO) <= 0)
            throw new IllegalArgumentException("Amount must be greater than zero.");
    }

    public String getAccountNumber() { return accountNumber; }
    public String getAccountHolder() { return accountHolder; }
    public String getAccountType() { return accountType; }
    public BigDecimal getBalance() { return balance; }
    public boolean isFrozen() { return frozen; }
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(new ArrayList<Transaction>(transactions));
    }

    void restoreState(BigDecimal savedBalance, boolean isFrozen,
                      BigDecimal savedWithdrawnToday, LocalDate savedWithdrawalDate) {
        validateNonNegative(savedBalance);
        validateNonNegative(savedWithdrawnToday);
        balance = money(savedBalance);
        frozen = isFrozen;
        withdrawnToday = money(savedWithdrawnToday);
        withdrawalDate = savedWithdrawalDate == null ? LocalDate.now() : savedWithdrawalDate;
    }

    public BigDecimal getWithdrawnToday() { return withdrawnToday; }
    public LocalDate getWithdrawalDate() { return withdrawalDate; }

    void addTransaction(Transaction transaction) { transactions.add(transaction); }

    public void deposit(BigDecimal amount) {
        validatePositive(amount);
        ensureActive();
        balance = balance.add(money(amount));
    }

    public void withdraw(BigDecimal amount) {
        validatePositive(amount);
        ensureActive();
        LocalDate today = LocalDate.now();
        if (!today.equals(withdrawalDate)) {
            withdrawalDate = today;
            withdrawnToday = BigDecimal.ZERO.setScale(2);
        }
        BigDecimal requested = money(amount);
        if (requested.compareTo(balance) > 0)
            throw new IllegalArgumentException("Insufficient balance.");
        if (withdrawnToday.add(requested).compareTo(DAILY_WITHDRAWAL_LIMIT) > 0)
            throw new IllegalArgumentException("Daily withdrawal limit of Rs. 25,000 exceeded.");
        balance = balance.subtract(requested);
        withdrawnToday = withdrawnToday.add(requested);
    }

    void credit(BigDecimal amount) {
        ensureActive();
        balance = balance.add(money(amount));
    }

    void debit(BigDecimal amount) {
        withdraw(amount);
    }

    public void freeze() { frozen = true; }
    public void unfreeze() { frozen = false; }

    private void ensureActive() {
        if (frozen) throw new IllegalArgumentException("This account is frozen. Contact the bank administrator.");
    }

    @Override
    public String toString() {
        return String.format("Account: %s | Holder: %s | Type: %s | Balance: Rs. %s | Status: %s",
                accountNumber, accountHolder, accountType, balance.toPlainString(),
                frozen ? "FROZEN" : "ACTIVE");
    }
}
