package exceptions;

/**
 * Parent of all custom exceptions in EventEase.
 * Because the GUI only needs to catch this ONE type, error handling stays simple.
 */
public class EventEaseException extends Exception {
    public EventEaseException(String message) {
        super(message);
    }
}
