package exceptions;

/** Thrown when user input is empty, malformed, or out of range. */
public class ValidationException extends EventEaseException {
    public ValidationException(String message) {
        super(message);
    }
}
