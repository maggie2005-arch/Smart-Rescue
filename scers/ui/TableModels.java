package scers.ui;

import java.time.LocalDateTime;
import java.util.function.Predicate;

import scers.dispatch.Ambulance;
import scers.emergency.Emergency;
import scers.hospital.Hospital;
import scers.location.Location;
import scers.transfer.HospitalTransfer;
import scers.transfer.Patient;

/** The table models used by the windows. Each one extends ListTableModel. */
final class TableModels {

    private TableModels() {
    }

    private static String time(LocalDateTime time) {
        return time == null ? "" : time.format(Emergency.DISPLAY_FORMAT);
    }

    static class EmergencyTableModel extends ListTableModel<Emergency> {
        private static final long serialVersionUID = 1L;

        EmergencyTableModel() {
            super("Incident", "Reported", "Type", "Severity", "Patients", "Location", "Status");
        }

        @Override
        protected Object valueAt(Emergency e, int column) {
            switch (column) {
                case 0: return e.getIncidentId();
                case 1: return time(e.getDateTime());
                case 2: return e.getType();
                case 3: return e.getSeverity();
                case 4: return e.getNumberOfPatients();
                case 5: return e.getLocation().getAddress();
                default: return e.getStatus();
            }
        }
    }

    static class AmbulanceTableModel extends ListTableModel<Ambulance> {
        private static final long serialVersionUID = 1L;

        AmbulanceTableModel() {
            super("Ambulance", "Registration", "Team", "Status");
        }

        @Override
        protected Object valueAt(Ambulance a, int column) {
            switch (column) {
                case 0: return a.getAmbulanceId();
                case 1: return a.getRegistrationNumber();
                case 2: return a.getTeam().getName();
                default: return a.getStatus();
            }
        }
    }

    static class PatientTableModel extends ListTableModel<Patient> {
        private static final long serialVersionUID = 1L;
        private Predicate<Patient> inTransfer = p -> false;

        PatientTableModel() {
            super("Patient", "Condition", "Assistance given", "Hospital needed", "Transfer");
        }

        void setTransferCheck(Predicate<Patient> check) {
            inTransfer = check;
        }

        @Override
        protected Object valueAt(Patient p, int column) {
            switch (column) {
                case 0: return p.getPatientId();
                case 1: return p.getCondition();
                case 2: return p.getAssistanceNotes();
                case 3: return p.needsHospital() ? "Yes - " + p.getRequiredSpecialty() : "No";
                default: return !p.needsHospital() ? "Not needed" : inTransfer.test(p) ? "Arranged" : "Waiting";
            }
        }
    }

    static class HospitalTableModel extends ListTableModel<Hospital> {
        private static final long serialVersionUID = 1L;
        private Location origin;

        HospitalTableModel() {
            super("Hospital", "Distance", "Free beds", "Emergency capacity", "Specialties");
        }

        void setOrigin(Location origin) {
            this.origin = origin;
        }

        @Override
        protected Object valueAt(Hospital h, int column) {
            switch (column) {
                case 0: return h.getName();
                case 1: return origin == null ? "" : String.format("%.1f km", h.getLocation().distanceTo(origin));
                case 2: return h.getAvailableBeds();
                case 3: return h.getEmergencyCapacity();
                default: return h.getSpecialties().toString().replace("[", "").replace("]", "");
            }
        }
    }

    static class TransferTableModel extends ListTableModel<HospitalTransfer> {
        private static final long serialVersionUID = 1L;

        TransferTableModel() {
            super("Transfer", "Hospital", "Patients", "Selected", "Transferred");
        }

        @Override
        protected Object valueAt(HospitalTransfer t, int column) {
            switch (column) {
                case 0: return t.getTransferId();
                case 1: return t.getHospital().getName();
                case 2: return t.getPatientCount();
                case 3: return time(t.getSelectedAt());
                default: return t.isCompleted() ? time(t.getTransferredAt()) : "In progress";
            }
        }
    }
}
