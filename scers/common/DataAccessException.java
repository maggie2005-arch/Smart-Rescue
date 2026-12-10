package scers.common;

/**
 * Thrown when a data file cannot be read or written, or contains bad data.
 * It wraps the original IOException (or parsing error) as its cause.
 */
public class DataAccessException extends ScersException {

    private static final long serialVersionUID = 1L;

    public DataAccessException(String message) {
        super(message);
    }

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
