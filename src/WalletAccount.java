import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

// Shared wallet state and transaction history live here; subclasses supply their rules.
public abstract class WalletAccount implements Transactable {

    private final String accountId;
    private final String ownerName;
    private BigDecimal balance;
    private final List<Transaction> transactionHistory;
    private final LocalDateTime accountCreationDate;

    // Shared wallet state and constructor validation belong in this base class.
    protected WalletAccount(String accountId, String ownerName, BigDecimal initialBalance) {
        this.accountId = requireText(accountId, "Account ID");
        this.ownerName = requireText(ownerName, "Owner name");

        if (initialBalance == null) {
            throw new InvalidAmountException("Initial balance must not be null.");
        }
        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Initial balance must not be negative.");
        }

        this.balance = MoneyUtils.roundMoney(initialBalance);
        this.transactionHistory = new ArrayList<>();
        this.accountCreationDate = LocalDateTime.now();
    }

    // Change the balance only after validating the amount.
    @Override
    public void deposit(BigDecimal amount) {
        BigDecimal validatedAmount = validateOperationAmount(amount);
        balance = MoneyUtils.add(balance, validatedAmount);

        recordTransaction(new Transaction(
                generateTransactionId(),
                TransactionType.DEPOSIT,
                null,
                accountId,
                validatedAmount,
                BigDecimal.ZERO,
                LocalDateTime.now(),
                TransactionStatus.SUCCESS,
                "Deposit into account " + accountId));
    }

    @Override
    public abstract void withdraw(BigDecimal amount);

    // Subclasses provide their own fee rules.
    public abstract BigDecimal calculateTransactionFee(BigDecimal amount);

    public abstract AccountType getAccountType();

    public String getAccountId() {
        return accountId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDateTime getAccountCreationDate() {
        return accountCreationDate;
    }

    // Return a copy so callers cannot change the wallet's stored history.
    public List<Transaction> getTransactionHistory() {
        return Collections.unmodifiableList(new ArrayList<>(transactionHistory));
    }

    protected void recordTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction must not be null.");
        }
        transactionHistory.add(transaction);
    }

    protected BigDecimal validateOperationAmount(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Amount must not be null.");
        }
        return MoneyUtils.validateAmount(amount);
    }

    protected boolean canAfford(BigDecimal debitAmount) {
        if (debitAmount == null) {
            throw new InvalidAmountException("Debit amount must not be null.");
        }
        return balance.compareTo(debitAmount) >= 0;
    }

    // This is the only shared path that subtracts money from a balance.
    protected void debitInternal(BigDecimal debitAmount) {
        BigDecimal validatedAmount = validateOperationAmount(debitAmount);
        if (!canAfford(validatedAmount)) {
            throw new InsufficientFundsException(
                    "Insufficient funds in account " + accountId
                            + ". Balance: " + MoneyUtils.format(balance)
                            + ", required: " + MoneyUtils.format(validatedAmount));
        }
        balance = MoneyUtils.subtract(balance, validatedAmount);
    }

    protected void creditInternal(BigDecimal creditAmount) {
        BigDecimal validatedAmount = validateOperationAmount(creditAmount);
        balance = MoneyUtils.add(balance, validatedAmount);
    }

    // Subclasses can add account-specific transfer checks.
    public void validateTransferOperation(BigDecimal amount) {
        validateOperationAmount(amount);
    }

    public void commitTransferUsage(BigDecimal amount) {
        validateOperationAmount(amount);
    }

    public void rollbackTransferUsage(BigDecimal amount) {
        validateOperationAmount(amount);
    }

    public BigDecimal calculateTransferDebit(BigDecimal grossAmount) {
        BigDecimal gross = validateOperationAmount(grossAmount);
        return MoneyUtils.add(gross, calculateTransactionFee(gross));
    }

    // Called after PaymentProcessor completes the transfer precondition checks.
    public void commitTransferDebit(String receiverAccountId,
                                    BigDecimal grossAmount,
                                    BigDecimal fee) {
        if (receiverAccountId == null || receiverAccountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Receiver account ID must not be blank.");
        }
        BigDecimal gross = validateOperationAmount(grossAmount);
        if (fee == null || fee.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Fee must not be null or negative.");
        }
        BigDecimal roundedFee = MoneyUtils.roundMoney(fee);
        BigDecimal totalDebit = MoneyUtils.add(gross, roundedFee);
        if (!canAfford(totalDebit)) {
            throw new InsufficientFundsException(
                    "Insufficient funds in account " + accountId
                            + ". Balance: " + MoneyUtils.format(balance)
                            + ", required: " + MoneyUtils.format(totalDebit));
        }

        debitInternal(totalDebit);
        recordTransaction(new Transaction(
                generateTransactionId(),
                TransactionType.TRANSFER,
                accountId,
                receiverAccountId.trim(),
                gross,
                roundedFee,
                LocalDateTime.now(),
                TransactionStatus.SUCCESS,
                "Transfer sent to account " + receiverAccountId.trim()));
    }

    // Record the matching incoming side of the transfer.
    public void commitTransferCredit(String senderAccountId, BigDecimal grossAmount) {
        if (senderAccountId == null || senderAccountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Sender account ID must not be blank.");
        }
        BigDecimal gross = validateOperationAmount(grossAmount);
        creditInternal(gross);
        recordTransaction(new Transaction(
                generateTransactionId(),
                TransactionType.TRANSFER,
                senderAccountId.trim(),
                accountId,
                gross,
                BigDecimal.ZERO,
                LocalDateTime.now(),
                TransactionStatus.SUCCESS,
                "Transfer received from account " + senderAccountId.trim()));
    }

    protected String generateTransactionId() {
        return "TX-" + UUID.randomUUID();
    }

    private static String requireText(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " must not be blank.");
        }
        return value.trim();
    }
}
