package exceptions;

/** Thrown when an action is not allowed in the current state (e.g. cancelled ticket used for attendance). */
public class InvalidOperationException extends EventEaseException {
    public InvalidOperationException(String message) {
        super(message);
    }
}
