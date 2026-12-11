package scers.transfer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import scers.common.DataAccessException;
import scers.common.NotFoundException;
import scers.common.ScersException;
import scers.common.ValidationException;
import scers.data.TransferRepository;
import scers.dispatch.Ambulance;
import scers.dispatch.DispatchManager;
import scers.emergency.Emergency;
import scers.emergency.EmergencyManager;
import scers.emergency.EmergencyStatus;
import scers.hospital.Hospital;
import scers.hospital.HospitalDirectory;
import scers.hospital.Specialty;

/** Records patients at the scene and their transfer to a hospital. */
public class TransferManager {

    private final TransferRepository repository;
    private final List<HospitalTransfer> transfers;
    private final EmergencyManager emergencyManager;
    private final DispatchManager dispatchManager;
    private final HospitalDirectory hospitalDirectory;

    public TransferManager(TransferRepository repository, EmergencyManager emergencyManager,
                           DispatchManager dispatchManager, HospitalDirectory hospitalDirectory) {
        this.repository = repository;
        this.transfers = new ArrayList<>(repository.findAll());
        this.emergencyManager = emergencyManager;
        this.dispatchManager = dispatchManager;
        this.hospitalDirectory = hospitalDirectory;
    }

    /** Records a patient. A null specialty means the patient was treated at the scene. */
    public Patient recordPatient(String incidentId, String condition, String notes, Specialty requiredSpecialty)
            throws NotFoundException, ValidationException, DataAccessException {
        Emergency emergency = requireOnScene(incidentId);
        if (condition == null || condition.isBlank()) {
            throw new ValidationException("Describe the patient's condition.");
        }
        Patient patient = new Patient(repository.nextPatientId(), emergency, condition.trim(), notes,
                requiredSpecialty != null, requiredSpecialty);
        repository.savePatient(patient);
        return patient;
    }

    /** Suitable hospitals for the given patients, nearest to the scene first. No IDs means all waiting patients. */
    public List<Hospital> findHospitalsFor(String incidentId, List<String> patientIds)
            throws NotFoundException, ValidationException {
        Emergency emergency = requireOnScene(incidentId);
        List<Patient> patients = patientsForTransfer(incidentId, patientIds);
        return hospitalDirectory.findSuitableHospitals(patients.size(), specialtiesOf(patients), emergency.getLocation());
    }

    public HospitalTransfer selectHospital(String incidentId, String hospitalId, List<String> patientIds)
            throws NotFoundException, ValidationException, DataAccessException {
        Emergency emergency = requireOnScene(incidentId);
        List<Patient> patients = patientsForTransfer(incidentId, patientIds);
        Hospital hospital = hospitalDirectory.findHospital(hospitalId);
        for (Specialty specialty : specialtiesOf(patients)) {
            if (!hospital.canAccept(patients.size(), specialty)) {
                throw new ValidationException(hospital.getName() + " cannot accept " + patients.size()
                        + " patient(s) needing " + specialty + " care.");
            }
        }
        Ambulance ambulance = dispatchManager.findAmbulanceFor(incidentId);
        if (ambulance == null) {
            throw new ValidationException("No ambulance is attending " + incidentId + ".");
        }
        hospitalDirectory.reserveBeds(hospitalId, patients.size());
        HospitalTransfer transfer = new HospitalTransfer(repository.nextId("TR-", 4), emergency, ambulance,
                hospital, patients, LocalDateTime.now().withNano(0), null);
        repository.save(transfer);
        transfers.add(transfer);
        return transfer;
    }

    /**
     * Confirms a hand-over. When every patient who needed a hospital has been
     * transferred, the emergency is marked Resolved and the ambulance released.
     */
    public void confirmTransfer(String transferId) throws ScersException {
        HospitalTransfer transfer = null;
        for (HospitalTransfer candidate : transfers) {
            if (candidate.getTransferId().equals(transferId)) {
                transfer = candidate;
            }
        }
        if (transfer == null) {
            throw new NotFoundException("Transfer", transferId);
        }
        transfer.confirmTransfer(LocalDateTime.now().withNano(0));
        repository.save(transfer);
        String incidentId = transfer.getEmergency().getIncidentId();
        if (allTransfersComplete(incidentId)) {
            dispatchManager.completeAttendance(incidentId);
        }
    }

    /** Marks the emergency Resolved when no patient is still waiting for a hospital transfer. */
    public void markResolved(String incidentId) throws ScersException {
        requireOnScene(incidentId);
        if (!allTransfersComplete(incidentId)) {
            throw new ValidationException("Some patients still need to be transferred to a hospital.");
        }
        dispatchManager.completeAttendance(incidentId);
    }

    public List<Patient> getPatients(String incidentId) {
        return repository.findPatients(incidentId);
    }

    public List<HospitalTransfer> getTransfers(String incidentId) {
        List<HospitalTransfer> found = new ArrayList<>();
        for (HospitalTransfer transfer : transfers) {
            if (transfer.getEmergency().getIncidentId().equals(incidentId)) {
                found.add(transfer);
            }
        }
        return found;
    }

    public boolean isInTransfer(Patient patient) {
        for (HospitalTransfer transfer : transfers) {
            if (transfer.includes(patient)) {
                return true;
            }
        }
        return false;
    }

    private boolean allTransfersComplete(String incidentId) {
        for (Patient patient : getPatients(incidentId)) {
            if (patient.needsHospital() && !isInTransfer(patient)) {
                return false;
            }
        }
        return getTransfers(incidentId).stream().allMatch(HospitalTransfer::isCompleted);
    }

    private Emergency requireOnScene(String incidentId) throws NotFoundException, ValidationException {
        Emergency emergency = emergencyManager.findEmergency(incidentId);
        if (emergency.getStatus() != EmergencyStatus.ON_SCENE) {
            throw new ValidationException("This can only be done while the ambulance is On Scene. "
                    + incidentId + " is " + emergency.getStatus() + ".");
        }
        return emergency;
    }

    private List<Patient> patientsForTransfer(String incidentId, List<String> patientIds)
            throws NotFoundException, ValidationException {
        List<Patient> chosen = new ArrayList<>();
        if (patientIds == null || patientIds.isEmpty()) {
            for (Patient patient : getPatients(incidentId)) {
                if (patient.needsHospital() && !isInTransfer(patient)) {
                    chosen.add(patient);
                }
            }
            if (chosen.isEmpty()) {
                throw new ValidationException("No recorded patient is waiting for a hospital.");
            }
            return chosen;
        }
        for (String id : patientIds) {
            Patient patient = repository.findPatient(id);
            if (patient == null) {
                throw new NotFoundException("Patient", id);
            }
            if (!patient.getEmergency().getIncidentId().equals(incidentId)) {
                throw new ValidationException(id + " belongs to a different emergency.");
            }
            if (!patient.needsHospital()) {
                throw new ValidationException(id + " was treated at the scene and does not need a hospital.");
            }
            if (isInTransfer(patient)) {
                throw new ValidationException(id + " already has a hospital transfer.");
            }
            chosen.add(patient);
        }
        return chosen;
    }

    private static Set<Specialty> specialtiesOf(List<Patient> patients) {
        Set<Specialty> specialties = EnumSet.noneOf(Specialty.class);
        for (Patient patient : patients) {
            if (patient.getRequiredSpecialty() != null) {
                specialties.add(patient.getRequiredSpecialty());
            }
        }
        return specialties;
    }
}
