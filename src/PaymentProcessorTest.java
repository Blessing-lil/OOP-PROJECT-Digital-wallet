import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

class PaymentProcessorTest {

    @Test
    void successfulDepositWithdrawalAndTransfer() {
        PaymentProcessor processor = new PaymentProcessor();
        PersonalWallet sender = new PersonalWallet(
                "P-1", "Sender", new BigDecimal("1000"), new BigDecimal("500"));
        MerchantWallet receiver = new MerchantWallet(
                "M-1", "Merchant", new BigDecimal("100"), new BigDecimal("2"));

        processor.processDeposit(sender, new BigDecimal("100"));
        assertEquals(new BigDecimal("1100.00"), sender.getBalance());

        processor.processWithdrawal(sender, new BigDecimal("100"));
        assertEquals(new BigDecimal("1000.00"), sender.getBalance());

        processor.transfer(sender, receiver, new BigDecimal("100"));
        assertEquals(new BigDecimal("900.00"), sender.getBalance());
        assertEquals(new BigDecimal("200.00"), receiver.getBalance());
    }

    @Test
    void transferToSameAccountAndInvalidAmountAreRejected() {
        PaymentProcessor processor = new PaymentProcessor();
        PersonalWallet wallet = new PersonalWallet(
                "P-1", "Owner", new BigDecimal("100"), new BigDecimal("500"));

        assertThrows(IllegalArgumentException.class,
                () -> processor.transfer(wallet, wallet, new BigDecimal("10")));
        assertThrows(InvalidAmountException.class,
                () -> processor.transfer(wallet,
                        new PersonalWallet("P-2", "Other",
                                new BigDecimal("100"), new BigDecimal("500")),
                        BigDecimal.ZERO));
    }

    @Test
    void failedTransferDoesNotChangeEitherWallet() {
        PaymentProcessor processor = new PaymentProcessor();
        PersonalWallet sender = new PersonalWallet(
                "P-1", "Sender", new BigDecimal("100"), new BigDecimal("500"));
        PersonalWallet receiver = new PersonalWallet(
                "P-2", "Receiver", new BigDecimal("100"), new BigDecimal("500"));

        assertThrows(InsufficientFundsException.class,
                () -> processor.transfer(sender, receiver, new BigDecimal("101")));
        assertEquals(new BigDecimal("100.00"), sender.getBalance());
        assertEquals(new BigDecimal("100.00"), receiver.getBalance());
    }

    @Test
    void personalDailyLimitIsEnforcedDuringTransfer() {
        PaymentProcessor processor = new PaymentProcessor();
        PersonalWallet sender = new PersonalWallet(
                "P-1", "Sender", new BigDecimal("1000"), new BigDecimal("200"));
        PersonalWallet receiver = new PersonalWallet(
                "P-2", "Receiver", new BigDecimal("100"), new BigDecimal("500"));

        assertThrows(DailyLimitExceededException.class,
                () -> processor.transfer(sender, receiver, new BigDecimal("201")));
        assertEquals(new BigDecimal("1000.00"), sender.getBalance());
        assertEquals(new BigDecimal("100.00"), receiver.getBalance());
    }

    @Test
    void merchantFeeIsChargedToSenderAndTransferIsRecorded() {
        PaymentProcessor processor = new PaymentProcessor();
        MerchantWallet sender = new MerchantWallet(
                "M-1", "Merchant", new BigDecimal("1000"), new BigDecimal("2"));
        PersonalWallet receiver = new PersonalWallet(
                "P-1", "Receiver", new BigDecimal("100"), new BigDecimal("500"));

        processor.transfer(sender, receiver, new BigDecimal("100"));
        assertEquals(new BigDecimal("898.00"), sender.getBalance());
        assertEquals(new BigDecimal("200.00"), receiver.getBalance());
        int transactionsWithExpectedFee = 0;
        List<Transaction> senderHistory = sender.getTransactionHistory();
        BigDecimal expectedFee = new BigDecimal("2.00");
        for (Transaction transaction : senderHistory) {
            BigDecimal transactionFee = transaction.getFee();
            if (transactionFee.compareTo(expectedFee) == 0) {
                transactionsWithExpectedFee++;
            }
        }
        assertEquals(1, transactionsWithExpectedFee);
        assertEquals(1, receiver.getTransactionHistory().size());
    }

    @Test
    void polymorphicCollectionAndLookupWork() {
        PaymentProcessor processor = new PaymentProcessor();
        WalletAccount personal = new PersonalWallet(
                "P-1", "Owner", new BigDecimal("100"), new BigDecimal("500"));
        WalletAccount merchant = new MerchantWallet(
                "M-1", "Owner", new BigDecimal("100"), new BigDecimal("2"));
        List<WalletAccount> accounts = new ArrayList<>();
        accounts.add(personal);
        accounts.add(merchant);

        List<WalletAccount> processed = processor.processAccounts(accounts);
        assertEquals(2, processed.size());
        assertEquals(personal, processor.findAccountById(accounts, "P-1"));
        assertEquals(merchant, processor.findAccountById(accounts, "M-1"));
    }
}
