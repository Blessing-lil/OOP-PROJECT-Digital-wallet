import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class MerchantWalletTest {

    @Test
    void validFeeCalculationAndZeroFee() {
        MerchantWallet merchant = new MerchantWallet(
                "M-1", "Merchant", new BigDecimal("1000"), new BigDecimal("2"));
        assertEquals(new BigDecimal("20.00"),
                merchant.calculateTransactionFee(new BigDecimal("1000")));

        MerchantWallet zeroFee = new MerchantWallet(
                "M-2", "Merchant", new BigDecimal("1000"), BigDecimal.ZERO);
        assertEquals(new BigDecimal("0.00"),
                zeroFee.calculateTransactionFee(new BigDecimal("100")));
    }

    @Test
    void invalidFeePercentageIsRejected() {
        assertThrows(InvalidAmountException.class,
                () -> new MerchantWallet("M-1", "Merchant",
                        new BigDecimal("100"), new BigDecimal("-1")));
        assertThrows(InvalidAmountException.class,
                () -> new MerchantWallet("M-1", "Merchant",
                        new BigDecimal("100"), new BigDecimal("101")));
    }

    @Test
    void withdrawalDeductsGrossAndFee() {
        MerchantWallet merchant = new MerchantWallet(
                "M-1", "Merchant", new BigDecimal("100000"), new BigDecimal("2"));
        merchant.withdraw(new BigDecimal("10000"));
        assertEquals(new BigDecimal("89800.00"), merchant.getBalance());
        assertEquals(new BigDecimal("9800.00"),
                merchant.getNetPayout(new BigDecimal("10000")));
    }

    @Test
    void insufficientFundsIncludesFeeAndPreservesBalance() {
        MerchantWallet merchant = new MerchantWallet(
                "M-1", "Merchant", new BigDecimal("100"), new BigDecimal("2"));
        BigDecimal before = merchant.getBalance();
        assertThrows(InsufficientFundsException.class,
                () -> merchant.withdraw(new BigDecimal("100")));
        assertEquals(before, merchant.getBalance());
    }
}
