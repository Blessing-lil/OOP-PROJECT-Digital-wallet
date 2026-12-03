import java.math.BigDecimal;
import java.time.LocalDateTime;

// Account IDs identify participants without creating references back to wallets.
public final class Transaction {

    private final String transactionId;
    private final TransactionType transactionType;
    private final String sourceAccountId;
    private final String destinationAccountId;
    private final BigDecimal amount;
    private final BigDecimal fee;
    private final LocalDateTime timestamp;
    private final TransactionStatus transactionStatus;
    private final String description;

    public Transaction(String transactionId,
                       TransactionType transactionType,
                       String sourceAccountId,
                       String destinationAccountId,
                       BigDecimal amount,
                       BigDecimal fee,
                       LocalDateTime timestamp,
                       TransactionStatus transactionStatus,
                       String description) {
        this.transactionId = requireText(transactionId, "Transaction ID");
        if (transactionType == null) {
            throw new NullPointerException("Transaction type must not be null.");
        }
        this.transactionType = transactionType;
        this.sourceAccountId = normalizeOptionalAccountId(sourceAccountId, "Source account ID");
        this.destinationAccountId = normalizeOptionalAccountId(destinationAccountId, "Destination account ID");
        this.amount = validateAmount(amount, "Transaction amount");

        if (fee == null) {
            throw new InvalidAmountException("Fee must not be null.");
        }
        if (fee.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Fee must not be negative.");
        }
        this.fee = MoneyUtils.roundMoney(fee);
        if (timestamp == null) {
            throw new NullPointerException("Transaction timestamp must not be null.");
        }
        this.timestamp = timestamp;
        if (transactionStatus == null) {
            throw new NullPointerException("Transaction status must not be null.");
        }
        this.transactionStatus = transactionStatus;
        this.description = requireText(description, "Description");
    }

    public String getTransactionId() {
        return transactionId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }

    public String getSourceAccountId() {
        return sourceAccountId;
    }

    public String getDestinationAccountId() {
        return destinationAccountId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public TransactionStatus getTransactionStatus() {
        return transactionStatus;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return "Transaction{"
                + "transactionId='" + transactionId + '\''
                + ", transactionType=" + transactionType
                + ", sourceAccountId='" + sourceAccountId + '\''
                + ", destinationAccountId='" + destinationAccountId + '\''
                + ", amount=" + MoneyUtils.format(amount)
                + ", fee=" + MoneyUtils.format(fee)
                + ", timestamp=" + timestamp
                + ", transactionStatus=" + transactionStatus
                + ", description='" + description + '\''
                + '}';
    }

    private static BigDecimal validateAmount(BigDecimal amount, String name) {
        if (amount == null) {
            throw new InvalidAmountException(name + " must not be null.");
        }
        return MoneyUtils.validateAmount(amount);
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank.");
        }
        return value.trim();
    }

    private static String normalizeOptionalAccountId(String accountId, String name) {
        if (accountId == null) {
            return null;
        }
        if (accountId.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank.");
        }
        return accountId.trim();
    }
}
