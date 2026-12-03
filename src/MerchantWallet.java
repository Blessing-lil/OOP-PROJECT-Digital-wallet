import java.math.BigDecimal;
import java.time.LocalDateTime;

// Fee is charged on top of gross: payout is gross minus fee; balance debit is gross plus fee.
public class MerchantWallet extends WalletAccount {

    private final BigDecimal feePercentage;

    public MerchantWallet(String accountId,
                          String ownerName,
                          BigDecimal initialBalance,
                          BigDecimal feePercentage) {
        super(accountId, ownerName, initialBalance);
        if (feePercentage == null) {
            throw new InvalidAmountException("Fee percentage must not be null.");
        }
        if (feePercentage.compareTo(BigDecimal.ZERO) < 0
                || feePercentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new InvalidAmountException("Fee percentage must be between 0 and 100.");
        }
        this.feePercentage = MoneyUtils.roundMoney(feePercentage);
    }

    // Keep decimal-literal callers compatible while storing money as BigDecimal.
    public MerchantWallet(String accountId,
                          String ownerName,
                          double initialBalance,
                          double feePercentage) {
        this(accountId,
                ownerName,
                BigDecimal.valueOf(initialBalance),
                BigDecimal.valueOf(feePercentage));
    }

    @Override
    public void withdraw(BigDecimal amount) {
        BigDecimal grossAmount = validateOperationAmount(amount);
        BigDecimal fee = calculateTransactionFee(grossAmount);
        BigDecimal totalDebit = MoneyUtils.add(grossAmount, fee);

        if (!canAfford(totalDebit)) {
            throw new InsufficientFundsException(
                    "Insufficient funds for merchant withdrawal from account "
                            + getAccountId()
                            + ". Balance: " + MoneyUtils.format(getBalance())
                            + ", required gross plus fee: "
                            + MoneyUtils.format(totalDebit));
        }

        debitInternal(totalDebit);
        recordTransaction(new Transaction(
                generateTransactionId(),
                TransactionType.WITHDRAWAL,
                getAccountId(),
                null,
                grossAmount,
                fee,
                LocalDateTime.now(),
                TransactionStatus.SUCCESS,
                "Merchant withdrawal; net payout "
                        + MoneyUtils.format(getNetPayout(grossAmount))));
    }

    @Override
    public BigDecimal calculateTransactionFee(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Amount must not be null.");
        }
        return MoneyUtils.calculatePercentage(
                MoneyUtils.validateAmount(amount),
                feePercentage);
    }

    public BigDecimal getNetPayout(BigDecimal grossAmount) {
        BigDecimal gross = validateOperationAmount(grossAmount);
        return MoneyUtils.subtract(gross, calculateTransactionFee(gross));
    }

    @Override
    public AccountType getAccountType() {
        return AccountType.MERCHANT;
    }

    public BigDecimal getFeePercentage() {
        return feePercentage;
    }

    public BigDecimal getTransactionFeePercentage() {
        return feePercentage;
    }
}
