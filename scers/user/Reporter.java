package scers.user;

/** A member of the public who reports an emergency, such as Adam in the scenario. */
public class Reporter extends User {

    public static final String ROLE = "REPORTER";

    private final String reporterType;

    public Reporter(String userId, String name, String contactNumber, String reporterType) {
        super(userId, name, contactNumber);
        this.reporterType = reporterType == null || reporterType.isBlank() ? "Public" : reporterType;
    }

    public String getReporterType() {
        return reporterType;
    }

    public boolean isContactable() {
        return !getContactNumber().isEmpty();
    }

    @Override
    public String getRole() {
        return ROLE;
    }
}
