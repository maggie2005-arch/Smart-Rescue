package scers.dispatch;

import java.util.ArrayList;
import java.util.List;

import scers.common.DataAccessException;
import scers.common.InvalidStatusTransitionException;
import scers.common.NotFoundException;
import scers.common.ValidationException;
import scers.data.AmbulanceRepository;
import scers.emergency.Emergency;
import scers.emergency.EmergencyManager;
import scers.emergency.EmergencyStatus;

/** Finds and assigns available ambulances, and releases them when attendance is complete. */
public class DispatchManager {

    private final AmbulanceRepository repository;
    private final List<Ambulance> ambulances;
    private final EmergencyManager emergencyManager;

    /** Loads the stored ambulances into this manager's list; the repository saves every change to file. */
    public DispatchManager(AmbulanceRepository repository, EmergencyManager emergencyManager) {
        this.repository = repository;
        this.ambulances = new ArrayList<>(repository.findAll());
        this.emergencyManager = emergencyManager;
    }

    public List<Ambulance> findAvailableAmbulances() {
        List<Ambulance> available = new ArrayList<>();
        for (Ambulance ambulance : ambulances) {
            if (ambulance.isAvailable()) {
                available.add(ambulance);
            }
        }
        return available;
    }

    public List<Ambulance> getAllAmbulances() {
        return new ArrayList<>(ambulances);
    }

    public void assignAmbulance(String incidentId, String ambulanceId)
            throws NotFoundException, ValidationException, DataAccessException {
        Emergency emergency = emergencyManager.findEmergency(incidentId);
        if (emergency.getStatus() != EmergencyStatus.VERIFIED) {
            throw new ValidationException("Only a verified emergency can be given an ambulance. "
                    + incidentId + " is " + emergency.getStatus() + ".");
        }
        Ambulance attending = findAmbulanceFor(incidentId);
        if (attending != null) {
            throw new ValidationException(incidentId + " already has " + attending.getAmbulanceId() + " assigned.");
        }
        Ambulance ambulance = null;
        for (Ambulance candidate : ambulances) {
            if (candidate.getAmbulanceId().equals(ambulanceId)) {
                ambulance = candidate;
            }
        }
        if (ambulance == null) {
            throw new NotFoundException("Ambulance", ambulanceId);
        }
        ambulance.assignTo(emergency);
        repository.save(ambulance);
    }

    /** The emergency the given team's ambulance is attending, or null if it has none. */
    public Emergency getAssignedEmergency(String teamId) {
        Ambulance ambulance = findAmbulanceForTeam(teamId);
        return ambulance == null ? null : ambulance.getCurrentEmergency();
    }

    public Ambulance findAmbulanceForTeam(String teamId) {
        for (Ambulance ambulance : ambulances) {
            if (ambulance.getTeam().getTeamId().equals(teamId)) {
                return ambulance;
            }
        }
        return null;
    }

    public Ambulance findAmbulanceFor(String incidentId) {
        for (Ambulance ambulance : ambulances) {
            Emergency current = ambulance.getCurrentEmergency();
            if (current != null && current.getIncidentId().equals(incidentId)) {
                return ambulance;
            }
        }
        return null;
    }

    /** Marks the emergency Resolved and frees its ambulance for the next emergency. */
    public void completeAttendance(String incidentId)
            throws NotFoundException, InvalidStatusTransitionException, DataAccessException {
        Ambulance ambulance = findAmbulanceFor(incidentId);
        emergencyManager.updateStatus(incidentId, EmergencyStatus.RESOLVED);
        if (ambulance != null) {
            ambulance.release();
            repository.save(ambulance);
        }
    }
}
