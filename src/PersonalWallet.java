import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;

// Withdrawals and outgoing transfers share a daily limit. The clock makes date changes testable.
public class PersonalWallet extends WalletAccount {

    private final BigDecimal dailyLimit;
    private final Clock clock;
    private LocalDate usageDate;
    private BigDecimal dailyUsedAmount;

    public PersonalWallet(String accountId,
                          String ownerName,
                          BigDecimal initialBalance,
                          BigDecimal dailyLimit) {
        this(accountId, ownerName, initialBalance, dailyLimit, Clock.systemDefaultZone());
    }

    public PersonalWallet(String accountId,
                          String ownerName,
                          BigDecimal initialBalance,
                          BigDecimal dailyLimit,
                          Clock clock) {
        super(accountId, ownerName, initialBalance);
        if (dailyLimit == null) {
            throw new InvalidAmountException("Daily limit must not be null.");
        }
        if (dailyLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Daily limit must be greater than zero.");
        }
        if (clock == null) {
            throw new IllegalArgumentException("Clock must not be null.");
        }

        this.dailyLimit = MoneyUtils.roundMoney(dailyLimit);
        this.clock = clock;
        this.usageDate = LocalDate.now(clock);
        this.dailyUsedAmount = BigDecimal.ZERO.setScale(MoneyUtils.SCALE);
    }

    // Existing callers may supply decimal literals; BigDecimal remains the stored money type.
    public PersonalWallet(String accountId,
                          String ownerName,
                          double initialBalance,
                          double dailyLimit) {
        this(accountId,
                ownerName,
                BigDecimal.valueOf(initialBalance),
                BigDecimal.valueOf(dailyLimit),
                Clock.systemDefaultZone());
    }

    @Override
    public void withdraw(BigDecimal amount) {
        BigDecimal validatedAmount = validateOperationAmount(amount);
        validateAndReserveDailyUsage(validatedAmount);

        if (!canAfford(validatedAmount)) {
            restoreDailyUsage(validatedAmount);
            throw new InsufficientFundsException(
                    "Insufficient funds in personal account " + getAccountId()
                            + ". Balance: " + MoneyUtils.format(getBalance())
                            + ", required: " + MoneyUtils.format(validatedAmount));
        }

        try {
            debitInternal(validatedAmount);
            recordTransaction(new Transaction(
                    generateTransactionId(),
                    TransactionType.WITHDRAWAL,
                    getAccountId(),
                    null,
                    validatedAmount,
                    BigDecimal.ZERO,
                    LocalDateTime.now(clock),
                    TransactionStatus.SUCCESS,
                    "Personal wallet withdrawal"));
        } catch (RuntimeException failure) {
            restoreDailyUsage(validatedAmount);
            throw failure;
        }
    }

    @Override
    public BigDecimal calculateTransactionFee(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Amount must not be null.");
        }
        return BigDecimal.ZERO.setScale(MoneyUtils.SCALE);
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.PERSONAL;
    }

    public BigDecimal getDailyLimit() {
        return dailyLimit;
    }

    public BigDecimal getDailyWithdrawalLimit() {
        return dailyLimit;
    }

    public BigDecimal getDailyUsedAmount() {
        resetUsageForNewDate();
        return dailyUsedAmount;
    }

    public BigDecimal getDailyUsage() {
        return getDailyUsedAmount();
    }

    // Check cumulative usage without changing it.
    public void validateDailyLimit(BigDecimal amount) {
        BigDecimal validatedAmount = validateOperationAmount(amount);
        resetUsageForNewDate();
        BigDecimal proposedUsage = MoneyUtils.add(dailyUsedAmount, validatedAmount);
        if (proposedUsage.compareTo(dailyLimit) > 0) {
            BigDecimal remaining = dailyLimit.subtract(dailyUsedAmount);
            if (remaining.compareTo(BigDecimal.ZERO) < 0) {
                remaining = BigDecimal.ZERO;
            }
            throw new DailyLimitExceededException(
                    "Daily limit exceeded for personal account " + getAccountId()
                            + ". Remaining today: " + MoneyUtils.format(remaining));
        }
    }

    public void recordDailyUsage(BigDecimal amount) {
        BigDecimal validatedAmount = validateOperationAmount(amount);
        resetUsageForNewDate();
        dailyUsedAmount = MoneyUtils.add(dailyUsedAmount, validatedAmount);
    }

    @Override
    public void validateTransferOperation(BigDecimal amount) {
        validateDailyLimit(amount);
    }

    @Override
    public void commitTransferUsage(BigDecimal amount) {
        recordDailyUsage(amount);
    }

    @Override
    public void rollbackTransferUsage(BigDecimal amount) {
        restoreDailyUsage(amount);
    }

    public void validateAndReserveDailyUsage(BigDecimal amount) {
        validateDailyLimit(amount);
        recordDailyUsage(amount);
    }

    // Restore the daily amount when the related withdrawal fails.
    public void restoreDailyUsage(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Amount must not be null.");
        }
        resetUsageForNewDate();
        BigDecimal restored = MoneyUtils.subtract(dailyUsedAmount, MoneyUtils.roundMoney(amount));
        dailyUsedAmount = restored.compareTo(BigDecimal.ZERO) < 0
                ? BigDecimal.ZERO.setScale(MoneyUtils.SCALE)
                : restored;
    }

    private void resetUsageForNewDate() {
        LocalDate today = LocalDate.now(clock);
        if (!today.equals(usageDate)) {
            usageDate = today;
            dailyUsedAmount = BigDecimal.ZERO.setScale(MoneyUtils.SCALE);
        }
    }
}
