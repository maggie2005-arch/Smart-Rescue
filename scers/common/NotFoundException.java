package scers.common;

/** Thrown when a record with the given ID does not exist. */
public class NotFoundException extends ScersException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String what, String id) {
        super(what + " '" + id + "' was not found.");
    }

    public NotFoundException(String message) {
        super(message);
    }
}
