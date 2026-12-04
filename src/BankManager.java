import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages accounts using Java Collections.
 * HashMap provides fast account lookup; HashSet tracks unique account numbers.
 */
public class BankManager {
    private final Map<String, BankAccount> accounts = new HashMap<String, BankAccount>();
    private final Set<String> accountNumbers = new HashSet<String>();
    private long nextAccountNumber = 1001L;

    public BankAccount createAccount(String holderName, BigDecimal openingBalance) {
        String accountNumber = String.valueOf(nextAccountNumber++);
        BankAccount account = new BankAccount(accountNumber, holderName, openingBalance);
        accounts.put(accountNumber, account);
        accountNumbers.add(accountNumber);
        return account;
    }

    public BankAccount findAccount(String accountNumber) {
        BankAccount account = accounts.get(accountNumber);
        if (account == null) {
            throw new IllegalArgumentException("Account not found.");
        }
        return account;
    }

    public void deposit(String accountNumber, BigDecimal amount) {
        findAccount(accountNumber).deposit(amount);
    }

    public void withdraw(String accountNumber, BigDecimal amount) {
        findAccount(accountNumber).withdraw(amount);
    }

    public List<BankAccount> getAllAccounts() {
        return Collections.unmodifiableList(new ArrayList<BankAccount>(accounts.values()));
    }

    public boolean hasAccounts() {
        return !accountNumbers.isEmpty();
    }
}
