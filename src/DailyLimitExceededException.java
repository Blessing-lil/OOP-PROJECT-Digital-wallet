// Signals that a personal-wallet operation exceeds its daily allowance.
public class DailyLimitExceededException extends RuntimeException {

    public DailyLimitExceededException(String message) {
        super(message);
    }
}
