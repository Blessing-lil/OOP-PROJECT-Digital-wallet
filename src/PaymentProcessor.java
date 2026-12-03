import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// Uses WalletAccount behavior so adding another wallet type does not require type checks here.
public class PaymentProcessor {

    public void processDeposit(WalletAccount account, BigDecimal amount) {
        validateAccount(account, "Deposit");
        account.deposit(amount);
    }

    public void processWithdrawal(WalletAccount account, BigDecimal amount) {
        validateAccount(account, "Withdrawal");
        account.withdraw(amount);
    }

    // Validate both sides first. The fee is paid by the sender.
    public void transfer(WalletAccount sender, WalletAccount receiver, BigDecimal amount) {
        validateAccount(sender, "Transfer sender");
        validateAccount(receiver, "Transfer receiver");
        if (sender.getAccountId().equals(receiver.getAccountId())) {
            throw new IllegalArgumentException("A wallet cannot transfer money to itself.");
        }
        if (amount == null) {
            throw new InvalidAmountException("Transfer amount must not be null.");
        }
        BigDecimal grossAmount = MoneyUtils.validateAmount(amount);

        sender.validateTransferOperation(grossAmount);
        BigDecimal fee = sender.calculateTransactionFee(grossAmount);
        if (fee == null || fee.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Transfer fee must not be null or negative.");
        }
        fee = MoneyUtils.roundMoney(fee);
        BigDecimal totalSenderDebit = MoneyUtils.add(grossAmount, fee);

        if (sender.getBalance().compareTo(totalSenderDebit) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds for transfer from account "
                            + sender.getAccountId()
                            + ". Balance: " + MoneyUtils.format(sender.getBalance())
                            + ", required gross plus fee: "
                            + MoneyUtils.format(totalSenderDebit));
        }

        if (receiver.getBalance() == null) {
            throw new IllegalArgumentException("Receiver balance must not be null.");
        }

        sender.commitTransferDebit(receiver.getAccountId(), grossAmount, fee);
        receiver.commitTransferCredit(sender.getAccountId(), grossAmount);
        sender.commitTransferUsage(grossAmount);
    }

    public void processTransfer(WalletAccount sender,
                                WalletAccount receiver,
                                BigDecimal amount) {
        transfer(sender, receiver, amount);
    }

    public void processAccounts(List<WalletAccount> accounts, BigDecimal amount) {
        if (accounts == null) {
            throw new IllegalArgumentException("Account collection must not be null.");
        }
        List<WalletAccount> copy = new ArrayList<>(accounts);
        for (WalletAccount account : copy) {
            validateAccount(account, "Collection processing");
            processDeposit(account, amount);
        }
    }

    // Return a copy so callers cannot change the supplied collection through this result.
    public List<WalletAccount> processAccounts(List<WalletAccount> accounts) {
        if (accounts == null) {
            throw new IllegalArgumentException("Account collection must not be null.");
        }
        List<WalletAccount> copy = new ArrayList<>(accounts);
        for (WalletAccount account : copy) {
            validateAccount(account, "Collection processing");
            account.calculateTransactionFee(BigDecimal.ONE);
        }
        return Collections.unmodifiableList(copy);
    }

    public WalletAccount findAccountById(List<WalletAccount> accounts, String accountId) {
        if (accounts == null) {
            throw new IllegalArgumentException("Account collection must not be null.");
        }
        if (accountId == null || accountId.trim().isEmpty()) {
            throw new IllegalArgumentException("Account ID must not be blank.");
        }

        for (WalletAccount account : accounts) {
            if (account != null && account.getAccountId().equals(accountId.trim())) {
                return account;
            }
        }
        return null;
    }

    private void validateAccount(WalletAccount account, String operation) {
        if (account == null) {
            throw new IllegalArgumentException(operation + " account must not be null.");
        }
    }
}
