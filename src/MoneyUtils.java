import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

// Central money rules: BigDecimal values are rounded to two places using HALF_UP.
public final class MoneyUtils {

    public static final int SCALE = 2;
    public static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    private MoneyUtils() {
    }

    public static BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Amount must not be null.");
        }
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
        return roundMoney(amount);
    }

    public static BigDecimal roundMoney(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Amount must not be null.");
        }
        return amount.setScale(SCALE, ROUNDING_MODE);
    }

    // Fee = amount * percentage / 100, rounded to the currency scale.
    public static BigDecimal calculatePercentage(BigDecimal amount, BigDecimal percentage) {
        BigDecimal validAmount = roundMoney(amount);
        if (percentage == null) {
            throw new IllegalArgumentException("Fee percentage must not be null.");
        }
        if (percentage.compareTo(BigDecimal.ZERO) < 0
                || percentage.compareTo(BigDecimal.valueOf(100)) > 0) {
            throw new IllegalArgumentException("Fee percentage must be between 0 and 100.");
        }

        BigDecimal percentageAmount = validAmount.multiply(percentage);
        BigDecimal fee = percentageAmount.divide(
                BigDecimal.valueOf(100), SCALE, ROUNDING_MODE);
        return roundMoney(fee);
    }

    public static BigDecimal add(BigDecimal first, BigDecimal second) {
        if (first == null) {
            throw new InvalidAmountException("First monetary value must not be null.");
        }
        if (second == null) {
            throw new InvalidAmountException("Second monetary value must not be null.");
        }
        return roundMoney(first.add(second));
    }

    public static BigDecimal subtract(BigDecimal minuend, BigDecimal subtrahend) {
        if (minuend == null) {
            throw new InvalidAmountException("Minuend must not be null.");
        }
        if (subtrahend == null) {
            throw new InvalidAmountException("Subtrahend must not be null.");
        }
        return roundMoney(minuend.subtract(subtrahend));
    }

    public static String format(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Amount must not be null.");
        }

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        symbols.setGroupingSeparator(',');
        DecimalFormat format = new DecimalFormat("#,##0.00", symbols);
        format.setRoundingMode(ROUNDING_MODE);
        return "UGX " + format.format(roundMoney(amount));
    }

    public static String formatMoney(BigDecimal amount) {
        return format(amount);
    }

}
