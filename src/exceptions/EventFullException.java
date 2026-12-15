package exceptions;

/** Thrown when an event has no remaining slots. */
public class EventFullException extends EventEaseException {
    public EventFullException(String message) {
        super(message);
    }
}
