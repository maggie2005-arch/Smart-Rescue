package scers.common;

/**
 * Base class for every expected problem in SmartRescue 2027.
 * It is a checked exception, so callers must either handle it or declare it.
 */
public class ScersException extends Exception {

    private static final long serialVersionUID = 1L;

    public ScersException(String message) {
        super(message);
    }

    public ScersException(String message, Throwable cause) {
        super(message, cause);
    }
}
