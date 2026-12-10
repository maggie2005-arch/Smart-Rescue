package scers.transfer;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import scers.common.ValidationException;
import scers.dispatch.Ambulance;
import scers.emergency.Emergency;
import scers.hospital.Hospital;

/** The transport of one or more patients from an emergency to a hospital. */
public class HospitalTransfer {

    private final String transferId;
    private final Emergency emergency;
    private final Ambulance ambulance;
    private final Hospital hospital;
    private final List<Patient> patients;
    private final LocalDateTime selectedAt;
    private LocalDateTime transferredAt;

    public HospitalTransfer(String transferId, Emergency emergency, Ambulance ambulance, Hospital hospital,
                            List<Patient> patients, LocalDateTime selectedAt, LocalDateTime transferredAt) {
        if (patients == null || patients.isEmpty()) {
            throw new IllegalArgumentException("A transfer needs at least one patient.");
        }
        this.transferId = transferId;
        this.emergency = emergency;
        this.ambulance = ambulance;
        this.hospital = hospital;
        this.patients = new ArrayList<>(patients);
        this.selectedAt = selectedAt;
        this.transferredAt = transferredAt;
    }

    /** Records that the patients have been handed over to the hospital. */
    public void confirmTransfer(LocalDateTime time) throws ValidationException {
        if (isCompleted()) {
            throw new ValidationException(transferId + " was already confirmed.");
        }
        transferredAt = time;
    }

    public boolean isCompleted() {
        return transferredAt != null;
    }

    public int getPatientCount() {
        return patients.size();
    }

    public boolean includes(Patient patient) {
        return patients.contains(patient);
    }

    public String getTransferId() {
        return transferId;
    }

    public Emergency getEmergency() {
        return emergency;
    }

    public Ambulance getAmbulance() {
        return ambulance;
    }

    public Hospital getHospital() {
        return hospital;
    }

    public List<Patient> getPatients() {
        return new ArrayList<>(patients);
    }

    public LocalDateTime getSelectedAt() {
        return selectedAt;
    }

    public LocalDateTime getTransferredAt() {
        return transferredAt;
    }
}
