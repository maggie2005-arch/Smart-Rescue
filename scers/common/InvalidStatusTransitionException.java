package scers.common;

/**
 * Thrown when an emergency is moved to a status that is out of order.
 * The required order is Reported, Verified, Responding, On Scene, Resolved, Closed.
 */
public class InvalidStatusTransitionException extends ScersException {

    private static final long serialVersionUID = 1L;

    public InvalidStatusTransitionException(String message) {
        super(message);
    }
}
