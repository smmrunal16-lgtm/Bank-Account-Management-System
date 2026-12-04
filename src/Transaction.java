import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Immutable record of a banking operation. */
public class Transaction {
    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String transactionId;
    private final LocalDateTime timestamp;
    private final String type;
    private final String fromAccount;
    private final String toAccount;
    private final BigDecimal amount;

    public Transaction(String transactionId, LocalDateTime timestamp, String type,
                       String fromAccount, String toAccount, BigDecimal amount) {
        this.transactionId = transactionId;
        this.timestamp = timestamp;
        this.type = type;
        this.fromAccount = fromAccount == null ? "-" : fromAccount;
        this.toAccount = toAccount == null ? "-" : toAccount;
        this.amount = amount;
    }

    public String getTransactionId() { return transactionId; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getType() { return type; }
    public String getFromAccount() { return fromAccount; }
    public String getToAccount() { return toAccount; }
    public BigDecimal getAmount() { return amount; }

    @Override
    public String toString() {
        return String.format("%s | %s | %-12s | From: %-8s | To: %-8s | Rs. %s",
                transactionId, timestamp.format(FORMAT), type,
                fromAccount, toAccount, amount.toPlainString());
    }
}
