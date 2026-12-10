package scers.common;

/** Thrown when user input or a requested action breaks a business rule. */
public class ValidationException extends ScersException {

    private static final long serialVersionUID = 1L;

    public ValidationException(String message) {
        super(message);
    }
}
