/**
 * Custom checked exception thrown when an order or menu operation is invalid
 * (e.g., empty cart checkout, unknown item ID, invalid price or quantity).
 */
public class InvalidOrderException extends Exception {
    public InvalidOrderException(String message) {
        super(message);
    }
}
