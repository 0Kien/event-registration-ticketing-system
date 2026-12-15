package exceptions;

/** Thrown when an event, participant, or ticket cannot be found. */
public class RecordNotFoundException extends EventEaseException {
    public RecordNotFoundException(String message) {
        super(message);
    }
}
