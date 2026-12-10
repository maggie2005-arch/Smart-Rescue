package scers.dispatch;

import scers.common.ValidationException;
import scers.emergency.Emergency;

/** An ambulance and the emergency it is currently attending, if any. */
public class Ambulance {

    private final String ambulanceId;
    private final String registrationNumber;
    private AmbulanceStatus status;
    private final AmbulanceTeam team;
    private Emergency currentEmergency;

    public Ambulance(String ambulanceId, String registrationNumber, AmbulanceStatus status, AmbulanceTeam team,
                     Emergency currentEmergency) {
        this.ambulanceId = ambulanceId;
        this.registrationNumber = registrationNumber;
        this.status = status;
        this.team = team;
        this.currentEmergency = currentEmergency;
    }

    public boolean isAvailable() {
        return status == AmbulanceStatus.AVAILABLE && currentEmergency == null;
    }

    public void assignTo(Emergency emergency) throws ValidationException {
        if (!isAvailable()) {
            throw new ValidationException(ambulanceId + " is not available (" + status + ").");
        }
        currentEmergency = emergency;
        status = AmbulanceStatus.ASSIGNED;
    }

    public void release() {
        currentEmergency = null;
        status = AmbulanceStatus.AVAILABLE;
    }

    public Emergency getCurrentEmergency() {
        return currentEmergency;
    }

    public String getAmbulanceId() {
        return ambulanceId;
    }

    public String getRegistrationNumber() {
        return registrationNumber;
    }

    public AmbulanceStatus getStatus() {
        return status;
    }

    public AmbulanceTeam getTeam() {
        return team;
    }

    @Override
    public String toString() {
        return ambulanceId + " (" + registrationNumber + ")";
    }
}
