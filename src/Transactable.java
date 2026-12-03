import java.math.BigDecimal;

// Shared operations supported by all wallet account types.
public interface Transactable {

    // Add money to the account.
    void deposit(BigDecimal amount);

    // Remove money according to the account's rules.
    void withdraw(BigDecimal amount);
}
