import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

class UserTest {

    @Test
    void validUserAndAccountRegistration() {
        User user = new User("U-1", "Test User");
        WalletAccount wallet = new PersonalWallet(
                "P-1", "Test User", new BigDecimal("100"), new BigDecimal("500"));
        user.addAccount(wallet);
        assertEquals(wallet, user.findAccountById("P-1"));
        assertEquals(1, user.getAccounts().size());
    }

    @Test
    void blankUserNameIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new User("U-1", " "));
    }

    @Test
    void duplicateAccountAndNullAccountAreRejected() {
        User user = new User("U-1", "Test User");
        WalletAccount wallet = new PersonalWallet(
                "P-1", "Test User", new BigDecimal("100"), new BigDecimal("500"));
        user.addAccount(wallet);
        assertThrows(IllegalArgumentException.class, () -> user.addAccount(wallet));
        assertThrows(IllegalArgumentException.class, () -> user.addAccount(null));
    }

    @Test
    void accountLookupAndDefensiveCollectionWork() {
        User user = new User("U-1", "Test User");
        assertNull(user.findAccountById("missing"));
        assertThrows(IllegalArgumentException.class,
                () -> user.findAccountById(" "));

        WalletAccount wallet = new PersonalWallet(
                "P-1", "Test User", new BigDecimal("100"), new BigDecimal("500"));
        user.addAccount(wallet);
        List<WalletAccount> returned = user.getAccounts();
        assertThrows(UnsupportedOperationException.class,
                () -> returned.add(wallet));
        assertTrue(returned.contains(wallet));
    }
}
