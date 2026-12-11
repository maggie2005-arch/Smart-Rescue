package scers.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import scers.SmartRescueSystem;
import scers.dispatch.AmbulanceTeam;
import scers.dispatch.DispatchManager;
import scers.emergency.Emergency;
import scers.emergency.EmergencyManager;
import scers.emergency.EmergencyStatus;
import scers.hospital.Hospital;
import scers.hospital.Specialty;
import scers.transfer.HospitalTransfer;
import scers.transfer.Patient;
import scers.transfer.TransferManager;
import scers.ui.TableModels.HospitalTableModel;
import scers.ui.TableModels.PatientTableModel;
import scers.ui.TableModels.TransferTableModel;

/** The ambulance team's view of its assigned emergency, its patients and their hospital transfers. */
public class AmbulanceTeamUI extends StaffUI<AmbulanceTeam> {

    private static final long serialVersionUID = 1L;
    private static final String TREATED_ON_SCENE = "No - treated at the scene";

    private final EmergencyManager emergencyManager;
    private final DispatchManager dispatchManager;
    private final TransferManager transferManager;

    private Emergency current;
    private List<String> searchedPatientIds = new ArrayList<>();

    private final JTextArea detailsArea = readOnlyArea(9);
    private final JButton respondingButton = button("Mark Responding", () -> setStatus(EmergencyStatus.RESPONDING));
    private final JButton onSceneButton = button("Mark On Scene", () -> setStatus(EmergencyStatus.ON_SCENE));
    private final JButton resolvedButton = button("Mark Resolved", () -> setStatus(EmergencyStatus.RESOLVED));
    private final JButton addPatientButton = button("Add patient", this::enterPatientDetails);
    private final JButton searchButton = button("Find suitable hospitals", this::searchHospitals);
    private final JButton selectButton = button("Select hospital", this::selectHospital);
    private final JButton confirmButton = button("Confirm patients handed over", this::confirmTransfer);

    private final PatientTableModel patientModel = new PatientTableModel();
    private final JTable patientTable = table(patientModel, true);
    private final HospitalTableModel hospitalModel = new HospitalTableModel();
    private final JTable hospitalTable = table(hospitalModel, false);
    private final TransferTableModel transferModel = new TransferTableModel();
    private final JTable transferTable = table(transferModel, false);
    private final JLabel hospitalHint = new JLabel(" ");

    public AmbulanceTeamUI(AmbulanceTeam team, SmartRescueSystem system) {
        super("Ambulance Team App", team, system.getAuthenticationManager(), 1100, 780);
        this.emergencyManager = system.getEmergencyManager();
        this.dispatchManager = system.getDispatchManager();
        this.transferManager = system.getTransferManager();
        patientModel.setTransferCheck(transferManager::isInTransfer);

        JPanel statusButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusButtons.add(respondingButton);
        statusButtons.add(onSceneButton);
        statusButtons.add(resolvedButton);
        JPanel emergencyPanel = new JPanel(new BorderLayout());
        emergencyPanel.add(scroll(detailsArea), BorderLayout.CENTER);
        emergencyPanel.add(statusButtons, BorderLayout.SOUTH);

        JPanel patientButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        patientButtons.add(addPatientButton);
        patientButtons.add(searchButton);
        patientButtons.add(new JLabel("Select patients first, or none to include everyone waiting."));
        JPanel patientPanel = new JPanel(new BorderLayout());
        patientPanel.add(scroll(patientTable), BorderLayout.CENTER);
        patientPanel.add(patientButtons, BorderLayout.SOUTH);

        JPanel hospitalButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        hospitalButtons.add(selectButton);
        hospitalButtons.add(hospitalHint);
        JPanel hospitalPanel = new JPanel(new BorderLayout());
        hospitalPanel.add(scroll(hospitalTable), BorderLayout.CENTER);
        hospitalPanel.add(hospitalButtons, BorderLayout.SOUTH);

        JPanel transferPanel = new JPanel(new BorderLayout());
        transferPanel.add(scroll(transferTable), BorderLayout.CENTER);
        JPanel transferButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        transferButtons.add(confirmButton);
        transferPanel.add(transferButtons, BorderLayout.SOUTH);

        JPanel top = new JPanel(new GridLayout(1, 2, 8, 0));
        top.add(titled("Assigned emergency", emergencyPanel));
        top.add(titled("Patients", patientPanel));
        JPanel bottom = new JPanel(new GridLayout(1, 2, 8, 0));
        bottom.add(titled("Suitable hospitals (nearest first)", hospitalPanel));
        bottom.add(titled("Hospital transfers", transferPanel));
        JPanel content = new JPanel(new GridLayout(2, 1, 0, 8));
        content.add(top);
        content.add(bottom);
        setContent(content);

        showAssignedEmergency();
    }

    public void showAssignedEmergency() {
        current = dispatchManager.getAssignedEmergency(user.getTeamId());
        if (current == null) {
            detailsArea.setText("No emergency is assigned to " + user.getName() + " ("
                    + String.join(", ", user.getMembers()) + ").\n\nPress Refresh after the operator assigns one.");
            patientModel.setRows(List.of());
            transferModel.setRows(List.of());
            clearHospitals();
        } else {
            detailsArea.setText(current.getDetails());
            detailsArea.setCaretPosition(0);
            patientModel.setRows(transferManager.getPatients(current.getIncidentId()));
            transferModel.setRows(transferManager.getTransfers(current.getIncidentId()));
        }
        EmergencyStatus status = current == null ? null : current.getStatus();
        boolean onScene = status == EmergencyStatus.ON_SCENE;
        respondingButton.setEnabled(status == EmergencyStatus.VERIFIED);
        onSceneButton.setEnabled(status == EmergencyStatus.RESPONDING);
        resolvedButton.setEnabled(onScene);
        addPatientButton.setEnabled(onScene);
        searchButton.setEnabled(onScene);
        selectButton.setEnabled(onScene);
        confirmButton.setEnabled(onScene);
    }

    public void setStatus(EmergencyStatus status) {
        if (current == null) {
            return;
        }
        String incidentId = current.getIncidentId();
        String message = status == EmergencyStatus.RESOLVED
                ? incidentId + " is Resolved. Your ambulance is available again."
                : incidentId + " is now " + status + ".";
        perform(() -> {
            if (status == EmergencyStatus.RESOLVED) {
                transferManager.markResolved(incidentId);
            } else {
                emergencyManager.updateStatus(incidentId, status);
            }
        }, message);
    }

    public void enterPatientDetails() {
        if (current == null) {
            return;
        }
        JTextField conditionField = new JTextField(24);
        JTextArea notesArea = new JTextArea(3, 24);
        notesArea.setLineWrap(true);
        JComboBox<Object> hospitalBox = new JComboBox<>();
        hospitalBox.addItem(TREATED_ON_SCENE);
        for (Specialty specialty : Specialty.values()) {
            hospitalBox.addItem(specialty);
        }
        int choice = JOptionPane.showConfirmDialog(this,
                form("Condition", conditionField, "Assistance given", scroll(notesArea),
                        "Hospital treatment needed?", hospitalBox),
                "Add patient to " + current.getIncidentId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        Object selected = hospitalBox.getSelectedItem();
        Specialty specialty = selected instanceof Specialty ? (Specialty) selected : null;
        String incidentId = current.getIncidentId();
        perform(() -> transferManager.recordPatient(incidentId, conditionField.getText(), notesArea.getText(),
                specialty), null);
    }

    public void searchHospitals() {
        if (current == null) {
            return;
        }
        List<String> ids = new ArrayList<>();
        for (int row : patientTable.getSelectedRows()) {
            ids.add(patientModel.getRow(patientTable.convertRowIndexToModel(row)).getPatientId());
        }
        String incidentId = current.getIncidentId();
        try {
            List<Hospital> hospitals = transferManager.findHospitalsFor(incidentId, ids);
            hospitalModel.setOrigin(current.getLocation());
            hospitalModel.setRows(hospitals);
            if (ids.isEmpty()) {
                for (Patient patient : patientModel.getRows()) {
                    if (patient.needsHospital() && !transferManager.isInTransfer(patient)) {
                        ids.add(patient.getPatientId());
                    }
                }
            }
            searchedPatientIds = ids;
            hospitalHint.setText("For patients " + String.join(", ", ids));
            if (hospitals.isEmpty()) {
                showError("No hospital can take " + ids.size() + " patient(s) with the care they need right now.");
            }
        } catch (scers.common.ScersException e) {
            clearHospitals();
            showError(e.getMessage());
        }
    }

    public void selectHospital() {
        if (current == null) {
            return;
        }
        Hospital hospital = selectedRow(hospitalTable, hospitalModel, "a hospital from the list");
        if (hospital == null) {
            return;
        }
        String incidentId = current.getIncidentId();
        List<String> ids = new ArrayList<>(searchedPatientIds);
        perform(() -> {
            transferManager.selectHospital(incidentId, hospital.getHospitalId(), ids);
            clearHospitals();
        }, hospital.getName() + " is expecting " + ids.size() + " patient(s). Beds are reserved.");
    }

    public void confirmTransfer() {
        if (current == null) {
            return;
        }
        HospitalTransfer transfer = selectedRow(transferTable, transferModel, "a transfer");
        if (transfer == null) {
            return;
        }
        Emergency emergency = current;
        if (perform(() -> transferManager.confirmTransfer(transfer.getTransferId()), null)) {
            showInfo(emergency.getStatus() == EmergencyStatus.RESOLVED
                    ? "Hand-over confirmed. Every patient is now at hospital, so " + emergency.getIncidentId()
                            + " is Resolved and your ambulance is available again."
                    : "Hand-over to " + transfer.getHospital().getName() + " confirmed.");
        }
    }

    private void clearHospitals() {
        hospitalModel.setRows(List.of());
        searchedPatientIds = new ArrayList<>();
        hospitalHint.setText(" ");
    }

    @Override
    protected void refresh() {
        showAssignedEmergency();
    }
}
