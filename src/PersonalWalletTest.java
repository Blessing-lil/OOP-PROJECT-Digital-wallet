import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class PersonalWalletTest {

    private PersonalWallet wallet(BigDecimal balance, BigDecimal limit) {
        return new PersonalWallet("P-TEST", "Test Owner", balance, limit);
    }

    private PersonalWallet walletWithClock(Clock clock) {
        return new PersonalWallet("P-CLOCK", "Test Owner",
                new BigDecimal("1000"), new BigDecimal("500"), clock);
    }

    @Test
    void validWalletCreationAndDeposit() {
        PersonalWallet wallet = wallet(new BigDecimal("100"), new BigDecimal("500"));
        wallet.deposit(new BigDecimal("50"));
        assertEquals(new BigDecimal("150.00"), wallet.getBalance());
    }

    @Test
    void invalidCreationArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new PersonalWallet("", "Owner", new BigDecimal("100"), new BigDecimal("500")));
        assertThrows(IllegalArgumentException.class,
                () -> new PersonalWallet("P-1", " ", new BigDecimal("100"), new BigDecimal("500")));
        assertThrows(InvalidAmountException.class,
                () -> new PersonalWallet("P-1", "Owner", new BigDecimal("-1"), new BigDecimal("500")));
        assertThrows(InvalidAmountException.class,
                () -> new PersonalWallet("P-1", "Owner", new BigDecimal("100"), BigDecimal.ZERO));
    }

    @Test
    void validWithdrawalUnderDailyLimit() {
        PersonalWallet wallet = wallet(new BigDecimal("1000"), new BigDecimal("500"));
        wallet.withdraw(new BigDecimal("300"));
        assertEquals(new BigDecimal("700.00"), wallet.getBalance());
        assertEquals(new BigDecimal("300.00"), wallet.getDailyUsedAmount());
    }

    @Test
    void withdrawalExceedingDailyLimitIsRejected() {
        PersonalWallet wallet = wallet(new BigDecimal("1000"), new BigDecimal("500"));
        assertThrows(DailyLimitExceededException.class,
                () -> wallet.withdraw(new BigDecimal("501")));
        assertEquals(new BigDecimal("1000.00"), wallet.getBalance());
        assertEquals(new BigDecimal("0.00"), wallet.getDailyUsedAmount());
    }

    @Test
    void cumulativeWithdrawalsCannotExceedDailyLimit() {
        PersonalWallet wallet = wallet(new BigDecimal("1000"), new BigDecimal("500"));
        wallet.withdraw(new BigDecimal("300"));
        assertThrows(DailyLimitExceededException.class,
                () -> wallet.withdraw(new BigDecimal("201")));
        assertEquals(new BigDecimal("700.00"), wallet.getBalance());
        assertEquals(new BigDecimal("300.00"), wallet.getDailyUsedAmount());
    }

    @Test
    void failedWithdrawalDoesNotAlterBalanceOrUsage() {
        PersonalWallet wallet = wallet(new BigDecimal("100"), new BigDecimal("500"));
        assertThrows(InsufficientFundsException.class,
                () -> wallet.withdraw(new BigDecimal("150")));
        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
        assertEquals(new BigDecimal("0.00"), wallet.getDailyUsedAmount());
    }

    @Test
    void zeroAndNegativeWithdrawalsAreRejected() {
        PersonalWallet wallet = wallet(new BigDecimal("100"), new BigDecimal("500"));
        assertThrows(InvalidAmountException.class,
                () -> wallet.withdraw(BigDecimal.ZERO));
        assertThrows(InvalidAmountException.class,
                () -> wallet.withdraw(new BigDecimal("-1")));
        assertEquals(new BigDecimal("100.00"), wallet.getBalance());
    }

    @Test
    void dailyUsageResetsWhenInjectedDateChanges() {
        Clock clock = Clock.fixed(
                Instant.parse("2026-01-10T12:00:00Z"), ZoneOffset.UTC);
        PersonalWallet wallet = walletWithClock(clock);
        wallet.withdraw(new BigDecimal("300"));

        Clock nextDay = Clock.fixed(
                Instant.parse("2026-01-11T12:00:00Z"), ZoneOffset.UTC);
        PersonalWallet nextDayWallet = new PersonalWallet(
                "P-CLOCK", "Test Owner",
                new BigDecimal("1000"), new BigDecimal("500"), nextDay);
        nextDayWallet.withdraw(new BigDecimal("300"));
        assertEquals(new BigDecimal("300.00"), nextDayWallet.getDailyUsedAmount());
    }
}
