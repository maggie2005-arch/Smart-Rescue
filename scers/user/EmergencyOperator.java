package scers.user;

import java.time.LocalTime;

/** Staff member who reviews, verifies and closes emergencies, such as Sarah in the scenario. */
public class EmergencyOperator extends StaffUser {

    public static final String ROLE = "OPERATOR";

    private final String operatorId;
    private final String shift;

    public EmergencyOperator(String userId, String name, String contactNumber, String username,
                             String passwordHash, String operatorId, String shift) {
        super(userId, name, contactNumber, username, passwordHash);
        this.operatorId = operatorId;
        this.shift = shift == null ? "DAY" : shift.toUpperCase();
    }

    public String getOperatorId() {
        return operatorId;
    }

    public String getShift() {
        return shift;
    }

    /** Day shift is 07:00 to 19:00; night shift covers the remaining hours. */
    public boolean isOnDuty() {
        int hour = LocalTime.now().getHour();
        boolean daytime = hour >= 7 && hour < 19;
        return "DAY".equals(shift) == daytime;
    }

    @Override
    public String getRole() {
        return ROLE;
    }
}
