// Signals a null, zero, negative, or otherwise invalid money amount.
public class InvalidAmountException extends IllegalArgumentException {

    public InvalidAmountException(String message) {
        super(message);
    }
}
