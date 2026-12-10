package scers.user;

/**
 * Any person known to the system. Shared fields and behaviour live here
 * so that Reporter and every kind of staff user inherit them.
 */
public abstract class User {

    private final String userId;
    private final String name;
    private final String contactNumber;

    protected User(String userId, String name, String contactNumber) {
        if (userId == null || userId.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("A user needs an ID and a name.");
        }
        this.userId = userId;
        this.name = name.trim();
        this.contactNumber = contactNumber == null ? "" : contactNumber.trim();
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public String getContactDetails() {
        return contactNumber.isEmpty() ? name : name + " (" + contactNumber + ")";
    }

    /** The kind of user, for example REPORTER or OPERATOR. Each subclass supplies its own. */
    public abstract String getRole();

    @Override
    public String toString() {
        return name;
    }
}
