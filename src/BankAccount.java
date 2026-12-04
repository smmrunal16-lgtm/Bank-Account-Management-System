import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Represents a bank account. Balance is kept in BigDecimal to avoid
 * floating-point rounding errors in monetary calculations.
 */
public class BankAccount {
    private final String accountNumber;
    private final String accountHolder;
    private BigDecimal balance;

    public BankAccount(String accountNumber, String accountHolder, BigDecimal openingBalance) {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number is required.");
        }
        if (accountHolder == null || accountHolder.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name is required.");
        }
        if (openingBalance == null || openingBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative.");
        }

        this.accountNumber = accountNumber;
        this.accountHolder = accountHolder.trim();
        this.balance = openingBalance.setScale(2, RoundingMode.HALF_UP);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        balance = balance.add(amount.setScale(2, RoundingMode.HALF_UP));
    }

    public void withdraw(BigDecimal amount) {
        validateAmount(amount);
        BigDecimal requested = amount.setScale(2, RoundingMode.HALF_UP);
        if (requested.compareTo(balance) > 0) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        balance = balance.subtract(requested);
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Enter an amount with at most two decimal places.");
        }
    }

    @Override
    public String toString() {
        return String.format("Account No: %s | Holder: %s | Balance: Rs. %s",
                accountNumber, accountHolder, balance.toPlainString());
    }
}
