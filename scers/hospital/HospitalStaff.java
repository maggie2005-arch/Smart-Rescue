package scers.hospital;

import scers.user.StaffUser;

/** A member of hospital staff who keeps the hospital's information up to date. */
public class HospitalStaff extends StaffUser {

    public static final String ROLE = "HOSPITAL_STAFF";

    private final String staffId;
    private final String jobTitle;

    public HospitalStaff(String userId, String name, String contactNumber, String username, String passwordHash,
                         String staffId, String jobTitle) {
        super(userId, name, contactNumber, username, passwordHash);
        this.staffId = staffId;
        this.jobTitle = jobTitle;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    @Override
    public String getRole() {
        return ROLE;
    }
}
