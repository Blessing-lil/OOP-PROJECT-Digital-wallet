import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// The user holds wallet references; the wallets can exist independently.
public class User {

    private final String userId;
    private String fullName;
    private final List<WalletAccount> accounts;

    public User(String userId, String fullName) {
        this.userId = requireText(userId, "User ID");
        this.fullName = requireText(fullName, "Full name");
        this.accounts = new ArrayList<>();
    }

    // User stores wallet references but does not control their lifetime.
    public void addAccount(WalletAccount account) {
        if (account == null) {
            throw new IllegalArgumentException("Wallet account must not be null.");
        }
        if (findAccountById(account.getAccountId()) != null) {
            throw new IllegalArgumentException(
                    "An account with ID " + account.getAccountId()
                            + " is already registered for user " + userId + ".");
        }
        accounts.add(account);
    }

    public List<WalletAccount> getAccounts() {
        return Collections.unmodifiableList(new ArrayList<>(accounts));
    }

    public WalletAccount findAccountById(String accountId) {
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Account ID must not be blank.");
        }

        String normalizedId = accountId.trim();
        for (WalletAccount account : accounts) {
            if (account.getAccountId().equals(normalizedId)) {
                return account;
            }
        }
        return null;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    @Override
    public String toString() {
        return "User{"
                + "userId='" + userId + '\''
                + ", fullName='" + fullName + '\''
                + ", accountCount=" + accounts.size()
                + '}';
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank.");
        }
        return value.trim();
    }
}
