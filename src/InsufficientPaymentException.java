/**
 * Custom checked exception thrown when payment fails due to insufficient cash or QR transfer amount.
 */
public class InsufficientPaymentException extends Exception {
    public InsufficientPaymentException(String message) {
        super(message);
    }
}
