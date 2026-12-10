package scers.emergency;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import scers.common.InvalidStatusTransitionException;
import scers.location.Location;
import scers.user.EmergencyOperator;
import scers.user.Reporter;

/** One reported emergency. It enforces the order its status may change in. */
public class Emergency {

    public static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm");

    private final String incidentId;
    private final LocalDateTime dateTime;
    private EmergencyType type;
    private Severity severity;
    private final String description;
    private final int numberOfPatients;
    private EmergencyStatus status;
    private final Location location;
    private final Reporter reporter;
    private EmergencyOperator operator;

    /** Creates a newly reported emergency. */
    public Emergency(String incidentId, Reporter reporter, Location location, EmergencyType type,
                     Severity severity, String description, int numberOfPatients) {
        this(incidentId, LocalDateTime.now().withNano(0), type, severity, description, numberOfPatients,
                EmergencyStatus.REPORTED, location, reporter, null);
    }

    /** Restores an emergency read from the data file. */
    public Emergency(String incidentId, LocalDateTime dateTime, EmergencyType type, Severity severity,
                     String description, int numberOfPatients, EmergencyStatus status, Location location,
                     Reporter reporter, EmergencyOperator operator) {
        if (numberOfPatients < 0) {
            throw new IllegalArgumentException("Number of patients cannot be negative.");
        }
        this.incidentId = incidentId;
        this.dateTime = dateTime;
        this.type = type;
        this.severity = severity;
        this.description = description;
        this.numberOfPatients = numberOfPatients;
        this.status = status;
        this.location = location;
        this.reporter = reporter;
        this.operator = operator;
    }

    /** The operator confirms the emergency and may correct the type and severity the reporter gave. */
    public void verify(EmergencyOperator operator, EmergencyType type, Severity severity)
            throws InvalidStatusTransitionException {
        if (operator == null || type == null || severity == null) {
            throw new IllegalArgumentException("Verification needs an operator, type and severity.");
        }
        updateStatus(EmergencyStatus.VERIFIED);
        this.operator = operator;
        this.type = type;
        this.severity = severity;
    }

    public void updateStatus(EmergencyStatus newStatus) throws InvalidStatusTransitionException {
        if (!canProgressTo(newStatus)) {
            EmergencyStatus allowed = status.next();
            throw new InvalidStatusTransitionException(incidentId + " is " + status + ", so it cannot move to "
                    + newStatus + ". " + (allowed == null ? "It is already closed." : "The next status is " + allowed + "."));
        }
        status = newStatus;
    }

    /** Only the next status in the lifecycle is allowed; statuses cannot be skipped or reversed. */
    public boolean canProgressTo(EmergencyStatus newStatus) {
        return newStatus != null && newStatus.ordinal() == status.ordinal() + 1;
    }

    public String getDetails() {
        return "Incident:   " + incidentId + "\n"
                + "Reported:   " + dateTime.format(DISPLAY_FORMAT) + "\n"
                + "Status:     " + status + "\n"
                + "Type:       " + type + "\n"
                + "Severity:   " + severity + "\n"
                + "Patients:   " + numberOfPatients + "\n"
                + "Location:   " + location.getAddress() + "\n"
                + "Reporter:   " + reporter.getContactDetails() + "\n"
                + "Operator:   " + (operator == null ? "not yet verified" : operator.getName()) + "\n"
                + "Description:\n" + description;
    }

    public String getIncidentId() {
        return incidentId;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public EmergencyType getType() {
        return type;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getDescription() {
        return description;
    }

    public int getNumberOfPatients() {
        return numberOfPatients;
    }

    public EmergencyStatus getStatus() {
        return status;
    }

    public Location getLocation() {
        return location;
    }

    public Reporter getReporter() {
        return reporter;
    }

    public EmergencyOperator getOperator() {
        return operator;
    }

    @Override
    public String toString() {
        return incidentId + " - " + type + " at " + location.getAddress();
    }
}
