package exceptions;

/** Thrown when an ID or registration already exists. */
public class DuplicateRecordException extends EventEaseException {
    public DuplicateRecordException(String message) {
        super(message);
    }
}
