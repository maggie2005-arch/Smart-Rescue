package scers.data;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import scers.common.DataAccessException;
import scers.emergency.Emergency;
import scers.emergency.EmergencyStatus;
import scers.emergency.EmergencyType;
import scers.emergency.Severity;
import scers.location.Location;
import scers.user.EmergencyOperator;
import scers.user.Reporter;

/** Stores emergencies and their status in emergencies.csv. */
public class EmergencyRepository extends Repository<Emergency> {

    private final UserRepository users;

    public EmergencyRepository(Path file, UserRepository users) {
        super(file);
        this.users = users;
    }

    public List<Emergency> findByStatus(EmergencyStatus status) {
        return search(e -> e.getStatus() == status);
    }

    @Override
    protected String idOf(Emergency emergency) {
        return emergency.getIncidentId();
    }

    @Override
    protected String[] header() {
        return new String[] {"incidentId", "dateTime", "type", "severity", "description", "numberOfPatients",
                "status", "address", "latitude", "longitude", "reporterId", "operatorId"};
    }

    @Override
    protected String[] toFields(Emergency e) {
        Location loc = e.getLocation();
        return new String[] {e.getIncidentId(), e.getDateTime().toString(), e.getType().name(),
                e.getSeverity().name(), e.getDescription(), String.valueOf(e.getNumberOfPatients()),
                e.getStatus().name(), loc.getAddress(), String.valueOf(loc.getLatitude()),
                String.valueOf(loc.getLongitude()), e.getReporter().getUserId(),
                e.getOperator() == null ? "" : e.getOperator().getUserId()};
    }

    @Override
    protected Emergency fromFields(String[] f) throws DataAccessException {
        requireFields(f, 12);
        EmergencyOperator operator = f[11].isEmpty() ? null : users.resolve(f[11], EmergencyOperator.class);
        return new Emergency(f[0], LocalDateTime.parse(f[1]), EmergencyType.valueOf(f[2]), Severity.valueOf(f[3]),
                f[4], Integer.parseInt(f[5]), EmergencyStatus.valueOf(f[6]),
                new Location(f[7], Double.parseDouble(f[8]), Double.parseDouble(f[9])),
                users.resolve(f[10], Reporter.class), operator);
    }
}
