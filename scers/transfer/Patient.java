package scers.transfer;

import scers.emergency.Emergency;
import scers.hospital.Specialty;

/** A person injured in an emergency, with the assistance given at the scene. */
public class Patient {

    private final String patientId;
    private final Emergency emergency;
    private final String condition;
    private String assistanceNotes;
    private final boolean requiresHospital;
    private final Specialty requiredSpecialty;

    public Patient(String patientId, Emergency emergency, String condition, String assistanceNotes,
                   boolean requiresHospital, Specialty requiredSpecialty) {
        this.patientId = patientId;
        this.emergency = emergency;
        this.condition = condition;
        this.assistanceNotes = assistanceNotes == null ? "" : assistanceNotes.trim();
        this.requiresHospital = requiresHospital;
        this.requiredSpecialty = requiresHospital ? requiredSpecialty : null;
    }

    public void recordAssistance(String notes) {
        if (notes == null || notes.isBlank()) {
            return;
        }
        assistanceNotes = assistanceNotes.isEmpty() ? notes.trim() : assistanceNotes + "; " + notes.trim();
    }

    public boolean needsHospital() {
        return requiresHospital;
    }

    public String getPatientId() {
        return patientId;
    }

    public Emergency getEmergency() {
        return emergency;
    }

    public String getCondition() {
        return condition;
    }

    public String getAssistanceNotes() {
        return assistanceNotes;
    }

    public Specialty getRequiredSpecialty() {
        return requiredSpecialty;
    }

    @Override
    public String toString() {
        return patientId + " (" + condition + ")";
    }
}
