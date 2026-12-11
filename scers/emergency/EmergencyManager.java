package scers.emergency;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import scers.common.DataAccessException;
import scers.common.InvalidStatusTransitionException;
import scers.common.NotFoundException;
import scers.common.ValidationException;
import scers.data.EmergencyRepository;
import scers.location.Location;
import scers.user.EmergencyOperator;
import scers.user.Reporter;

/**
 * Records emergencies, issues incident IDs and is the only class that
 * changes an emergency's status, so the order is enforced in one place.
 */
public class EmergencyManager {

    private static final String ID_PREFIX = "INC-";
    private static final int MAX_PATIENTS = 500;

    private final EmergencyRepository repository;
    private final List<Emergency> emergencies;
    private int nextIncidentNumber;

    /** Loads the stored emergencies into this manager's list; the repository saves every change to file. */
    public EmergencyManager(EmergencyRepository repository) {
        this.repository = repository;
        this.emergencies = new ArrayList<>(repository.findAll());
        this.nextIncidentNumber = repository.nextNumber(ID_PREFIX);
    }

    public Emergency reportEmergency(Reporter reporter, Location location, EmergencyType type, Severity severity,
                                     String description, int numberOfPatients)
            throws ValidationException, DataAccessException {
        if (reporter == null) {
            throw new ValidationException("Reporter details are required.");
        }
        if (location == null) {
            throw new ValidationException("Enter where the emergency is.");
        }
        if (type == null || severity == null) {
            throw new ValidationException("Choose the type and severity of the emergency.");
        }
        if (description == null || description.isBlank()) {
            throw new ValidationException("Describe the situation.");
        }
        if (numberOfPatients < 0 || numberOfPatients > MAX_PATIENTS) {
            throw new ValidationException("Number of injured people must be between 0 and " + MAX_PATIENTS + ".");
        }
        Emergency emergency = new Emergency(generateIncidentId(), reporter, location, type, severity,
                description.trim(), numberOfPatients);
        repository.save(emergency);
        emergencies.add(emergency);
        return emergency;
    }

    public List<Emergency> getReportedEmergencies() {
        List<Emergency> reported = new ArrayList<>();
        for (Emergency emergency : emergencies) {
            if (emergency.getStatus() == EmergencyStatus.REPORTED) {
                reported.add(emergency);
            }
        }
        return reported;
    }

    /** All emergencies, newest first. */
    public List<Emergency> getAllEmergencies() {
        return searchEmergencies("");
    }

    /** Searches incident ID, location, description, type and reporter name. Newest first. */
    public List<Emergency> searchEmergencies(String text) {
        String query = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        List<Emergency> results = new ArrayList<>();
        for (Emergency e : emergencies) {
            if (query.isEmpty()
                    || e.getIncidentId().toLowerCase(Locale.ROOT).contains(query)
                    || e.getLocation().getAddress().toLowerCase(Locale.ROOT).contains(query)
                    || e.getDescription().toLowerCase(Locale.ROOT).contains(query)
                    || e.getType().toString().toLowerCase(Locale.ROOT).contains(query)
                    || e.getReporter().getName().toLowerCase(Locale.ROOT).contains(query)) {
                results.add(e);
            }
        }
        results.sort(Comparator.comparing(Emergency::getDateTime).reversed());
        return results;
    }

    public void verifyEmergency(String incidentId, EmergencyOperator operator, EmergencyType type, Severity severity)
            throws NotFoundException, InvalidStatusTransitionException, DataAccessException {
        Emergency emergency = findEmergency(incidentId);
        emergency.verify(operator, type, severity);
        repository.save(emergency);
    }

    public void updateStatus(String incidentId, EmergencyStatus newStatus)
            throws NotFoundException, InvalidStatusTransitionException, DataAccessException {
        Emergency emergency = findEmergency(incidentId);
        emergency.updateStatus(newStatus);
        repository.save(emergency);
    }

    public void closeEmergency(String incidentId, EmergencyOperator operator)
            throws ValidationException, NotFoundException, InvalidStatusTransitionException, DataAccessException {
        if (operator == null) {
            throw new ValidationException("Only an emergency operator can close an emergency.");
        }
        updateStatus(incidentId, EmergencyStatus.CLOSED);
    }

    public Emergency findEmergency(String incidentId) throws NotFoundException {
        for (Emergency emergency : emergencies) {
            if (emergency.getIncidentId().equals(incidentId)) {
                return emergency;
            }
        }
        throw new NotFoundException("Emergency", incidentId);
    }

    private String generateIncidentId() {
        return String.format("%s%04d", ID_PREFIX, nextIncidentNumber++);
    }
}
