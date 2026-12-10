package scers.data;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import scers.common.DataAccessException;
import scers.dispatch.Ambulance;
import scers.emergency.Emergency;
import scers.hospital.Hospital;
import scers.hospital.Specialty;
import scers.transfer.HospitalTransfer;
import scers.transfer.Patient;

/**
 * Stores hospital transfers in transfers.csv and patients in patients.csv.
 * Patients are kept by an inner repository that reuses the same base class.
 */
public class TransferRepository extends Repository<HospitalTransfer> {

    private final PatientStore patients;
    private final EmergencyRepository emergencies;
    private final AmbulanceRepository ambulances;
    private final HospitalRepository hospitals;

    public TransferRepository(Path transfersFile, Path patientsFile, EmergencyRepository emergencies,
                              AmbulanceRepository ambulances, HospitalRepository hospitals) {
        super(transfersFile);
        this.patients = new PatientStore(patientsFile);
        this.emergencies = emergencies;
        this.ambulances = ambulances;
        this.hospitals = hospitals;
    }

    /** Patients are loaded first because transfers refer to them. */
    @Override
    public void load() throws DataAccessException {
        patients.load();
        super.load();
    }

    public void savePatient(Patient patient) throws DataAccessException {
        patients.save(patient);
    }

    public Patient findPatient(String patientId) {
        return patients.findById(patientId);
    }

    public List<Patient> findPatients(String incidentId) {
        return patients.search(p -> p.getEmergency().getIncidentId().equals(incidentId));
    }

    public String nextPatientId() {
        return patients.nextId("P-", 4);
    }

    @Override
    protected String idOf(HospitalTransfer transfer) {
        return transfer.getTransferId();
    }

    @Override
    protected String[] header() {
        return new String[] {"transferId", "incidentId", "ambulanceId", "hospitalId", "selectedAt",
                "transferredAt", "patientIds"};
    }

    @Override
    protected String[] toFields(HospitalTransfer t) {
        List<String> ids = new ArrayList<>();
        for (Patient p : t.getPatients()) {
            ids.add(p.getPatientId());
        }
        return new String[] {t.getTransferId(), t.getEmergency().getIncidentId(), t.getAmbulance().getAmbulanceId(),
                t.getHospital().getHospitalId(), t.getSelectedAt().toString(),
                t.getTransferredAt() == null ? "" : t.getTransferredAt().toString(), join(ids)};
    }

    @Override
    protected HospitalTransfer fromFields(String[] f) throws DataAccessException {
        requireFields(f, 7);
        Ambulance ambulance = ambulances.findById(f[2]);
        Hospital hospital = hospitals.findById(f[3]);
        if (ambulance == null || hospital == null) {
            throw new DataAccessException("unknown ambulance or hospital in transfer " + f[0] + ".");
        }
        List<Patient> transferred = new ArrayList<>();
        for (String id : split(f[6])) {
            Patient patient = patients.findById(id);
            if (patient == null) {
                throw new DataAccessException("unknown patient '" + id + "'.");
            }
            transferred.add(patient);
        }
        return new HospitalTransfer(f[0], findEmergency(f[1]), ambulance, hospital, transferred,
                LocalDateTime.parse(f[4]), f[5].isEmpty() ? null : LocalDateTime.parse(f[5]));
    }

    private Emergency findEmergency(String incidentId) throws DataAccessException {
        Emergency emergency = emergencies.findById(incidentId);
        if (emergency == null) {
            throw new DataAccessException("unknown emergency '" + incidentId + "'.");
        }
        return emergency;
    }

    /** Keeps patients in their own file, using the same base class as every other repository. */
    private class PatientStore extends Repository<Patient> {

        PatientStore(Path file) {
            super(file);
        }

        @Override
        protected String idOf(Patient patient) {
            return patient.getPatientId();
        }

        @Override
        protected String[] header() {
            return new String[] {"patientId", "incidentId", "condition", "assistanceNotes", "requiresHospital",
                    "requiredSpecialty"};
        }

        @Override
        protected String[] toFields(Patient p) {
            return new String[] {p.getPatientId(), p.getEmergency().getIncidentId(), p.getCondition(),
                    p.getAssistanceNotes(), String.valueOf(p.needsHospital()),
                    p.getRequiredSpecialty() == null ? "" : p.getRequiredSpecialty().name()};
        }

        @Override
        protected Patient fromFields(String[] f) throws DataAccessException {
            requireFields(f, 6);
            return new Patient(f[0], findEmergency(f[1]), f[2], f[3], Boolean.parseBoolean(f[4]),
                    f[5].isEmpty() ? null : Specialty.valueOf(f[5]));
        }
    }
}
