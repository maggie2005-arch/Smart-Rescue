package scers.data;

import java.nio.file.Path;
import java.util.List;

import scers.common.DataAccessException;
import scers.dispatch.Ambulance;
import scers.dispatch.AmbulanceStatus;
import scers.dispatch.AmbulanceTeam;
import scers.emergency.Emergency;

/** Stores ambulances, their teams and current assignment in ambulances.csv. */
public class AmbulanceRepository extends Repository<Ambulance> {

    private final UserRepository users;
    private final EmergencyRepository emergencies;

    public AmbulanceRepository(Path file, UserRepository users, EmergencyRepository emergencies) {
        super(file);
        this.users = users;
        this.emergencies = emergencies;
    }

    public List<Ambulance> findByStatus(AmbulanceStatus status) {
        return search(a -> a.getStatus() == status);
    }

    @Override
    protected String idOf(Ambulance ambulance) {
        return ambulance.getAmbulanceId();
    }

    @Override
    protected String[] header() {
        return new String[] {"ambulanceId", "registrationNumber", "status", "teamUserId", "currentIncidentId"};
    }

    @Override
    protected String[] toFields(Ambulance a) {
        return new String[] {a.getAmbulanceId(), a.getRegistrationNumber(), a.getStatus().name(),
                a.getTeam().getUserId(),
                a.getCurrentEmergency() == null ? "" : a.getCurrentEmergency().getIncidentId()};
    }

    @Override
    protected Ambulance fromFields(String[] f) throws DataAccessException {
        requireFields(f, 5);
        Emergency current = null;
        if (!f[4].isEmpty()) {
            current = emergencies.findById(f[4]);
            if (current == null) {
                throw new DataAccessException("unknown emergency '" + f[4] + "'.");
            }
        }
        return new Ambulance(f[0], f[1], AmbulanceStatus.valueOf(f[2]), users.resolve(f[3], AmbulanceTeam.class),
                current);
    }
}
