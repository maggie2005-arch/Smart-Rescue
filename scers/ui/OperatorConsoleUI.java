package scers.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import scers.SmartRescueSystem;
import scers.dispatch.Ambulance;
import scers.dispatch.DispatchManager;
import scers.emergency.Emergency;
import scers.emergency.EmergencyManager;
import scers.emergency.EmergencyStatus;
import scers.emergency.EmergencyType;
import scers.emergency.Severity;
import scers.ui.TableModels.AmbulanceTableModel;
import scers.ui.TableModels.EmergencyTableModel;
import scers.user.EmergencyOperator;

/** Where an emergency operator reviews, verifies, assigns an ambulance to and closes emergencies. */
public class OperatorConsoleUI extends StaffUI<EmergencyOperator> {

    private static final long serialVersionUID = 1L;
    private static final String ALL_STATUSES = "All statuses";

    private final EmergencyManager emergencyManager;
    private final DispatchManager dispatchManager;

    private final EmergencyTableModel emergencyModel = new EmergencyTableModel();
    private final JTable emergencyTable = table(emergencyModel, false);
    private final AmbulanceTableModel ambulanceModel = new AmbulanceTableModel();
    private final JTable ambulanceTable = table(ambulanceModel, false);
    private final JTextArea detailsArea = readOnlyArea(12);
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<Object> statusFilter = new JComboBox<>();

    public OperatorConsoleUI(EmergencyOperator operator, SmartRescueSystem system) {
        super("Operator Console", operator, system.getAuthenticationManager(), 1180, 720);
        this.emergencyManager = system.getEmergencyManager();
        this.dispatchManager = system.getDispatchManager();

        statusFilter.addItem(ALL_STATUSES);
        for (EmergencyStatus status : EmergencyStatus.values()) {
            statusFilter.addItem(status);
        }
        statusFilter.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search"));
        searchBar.add(searchField);
        searchBar.add(button("Search", this::refresh));
        searchBar.add(statusFilter);
        searchBar.add(button("Show reported emergencies", this::showReportedEmergencies));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.add(button("Verify selected", this::verifySelected));
        actions.add(button("Assign selected ambulance", this::assignSelected));
        actions.add(button("Close selected", this::closeSelected));

        JPanel left = new JPanel(new BorderLayout());
        left.add(searchBar, BorderLayout.NORTH);
        left.add(titled("Emergencies", scroll(emergencyTable)), BorderLayout.CENTER);
        left.add(actions, BorderLayout.SOUTH);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 8));
        right.add(titled("Selected emergency", scroll(detailsArea)));
        right.add(titled("Available ambulances", scroll(ambulanceTable)));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, right);
        split.setResizeWeight(0.62);
        setContent(split);

        emergencyTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedDetails();
            }
        });
        refresh();
    }

    public void showReportedEmergencies() {
        searchField.setText("");
        statusFilter.setSelectedItem(EmergencyStatus.REPORTED);
        refresh();
    }

    public void verifySelected() {
        Emergency emergency = selectedRow(emergencyTable, emergencyModel, "an emergency");
        if (emergency == null) {
            return;
        }
        JComboBox<EmergencyType> typeBox = new JComboBox<>(EmergencyType.values());
        typeBox.setSelectedItem(emergency.getType());
        JComboBox<Severity> severityBox = new JComboBox<>(Severity.values());
        severityBox.setSelectedItem(emergency.getSeverity());
        int choice = JOptionPane.showConfirmDialog(this,
                form("Confirm or correct the type", typeBox, "Confirm or correct the severity", severityBox),
                "Verify " + emergency.getIncidentId(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.OK_OPTION) {
            perform(() -> emergencyManager.verifyEmergency(emergency.getIncidentId(), user,
                    (EmergencyType) typeBox.getSelectedItem(), (Severity) severityBox.getSelectedItem()),
                    emergency.getIncidentId() + " is verified. Now assign an available ambulance.");
        }
    }

    public void showAvailableAmbulances() {
        ambulanceModel.setRows(dispatchManager.findAvailableAmbulances());
    }

    public void assignSelected() {
        Emergency emergency = selectedRow(emergencyTable, emergencyModel, "an emergency");
        if (emergency == null) {
            return;
        }
        Ambulance ambulance = selectedRow(ambulanceTable, ambulanceModel, "an available ambulance");
        if (ambulance == null) {
            return;
        }
        perform(() -> dispatchManager.assignAmbulance(emergency.getIncidentId(), ambulance.getAmbulanceId()),
                ambulance.getAmbulanceId() + " (" + ambulance.getTeam().getName() + ") is assigned to "
                        + emergency.getIncidentId() + ".");
    }

    public void closeSelected() {
        Emergency emergency = selectedRow(emergencyTable, emergencyModel, "an emergency");
        if (emergency == null || !confirm("Close " + emergency.getIncidentId() + "? This cannot be undone.")) {
            return;
        }
        perform(() -> emergencyManager.closeEmergency(emergency.getIncidentId(), user),
                emergency.getIncidentId() + " is closed.");
    }

    @Override
    protected void refresh() {
        int selectedRow = emergencyTable.getSelectedRow();
        Emergency selected = selectedRow < 0 ? null : emergencyModel.getRow(selectedRow);

        List<Emergency> shown = new ArrayList<>();
        Object filter = statusFilter.getSelectedItem();
        for (Emergency e : emergencyManager.searchEmergencies(searchField.getText())) {
            if (ALL_STATUSES.equals(filter) || e.getStatus() == filter) {
                shown.add(e);
            }
        }
        emergencyModel.setRows(shown);
        int index = selected == null ? -1 : emergencyModel.indexOf(selected);
        if (index >= 0) {
            emergencyTable.setRowSelectionInterval(index, index);
        }
        showAvailableAmbulances();
        showSelectedDetails();
    }

    private void showSelectedDetails() {
        int row = emergencyTable.getSelectedRow();
        if (row < 0) {
            detailsArea.setText("Select an emergency to see its details.");
            return;
        }
        Emergency emergency = emergencyModel.getRow(row);
        Ambulance ambulance = dispatchManager.findAmbulanceFor(emergency.getIncidentId());
        detailsArea.setText(emergency.getDetails() + "\n\nAmbulance:  "
                + (ambulance == null ? "none attending" : ambulance + ", " + ambulance.getTeam().getName()));
        detailsArea.setCaretPosition(0);
    }
}
