package scers.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import scers.SmartRescueSystem;
import scers.common.ValidationException;
import scers.emergency.Emergency;
import scers.emergency.EmergencyManager;
import scers.emergency.EmergencyType;
import scers.emergency.Severity;
import scers.location.Location;
import scers.user.AuthenticationManager;
import scers.user.Reporter;

/** Public form for reporting an emergency. Shows the incident ID once it is recorded. */
public class ReportEmergencyUI extends BaseUI {

    private static final long serialVersionUID = 1L;

    private final AuthenticationManager authenticationManager;
    private final EmergencyManager emergencyManager;

    private final JTextField nameField = new JTextField(22);
    private final JTextField contactField = new JTextField(22);
    private final JComboBox<Location> zoneBox = new JComboBox<>(Location.cityZones().toArray(new Location[0]));
    private final JTextField streetField = new JTextField(22);
    private final JComboBox<EmergencyType> typeBox = new JComboBox<>(EmergencyType.values());
    private final JComboBox<Severity> severityBox = new JComboBox<>(Severity.values());
    private final JSpinner patientsSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 500, 1));
    private final JTextArea descriptionArea = new JTextArea(5, 22);

    public ReportEmergencyUI(SmartRescueSystem system) {
        super("Report an Emergency", 520, 520);
        this.authenticationManager = system.getAuthenticationManager();
        this.emergencyManager = system.getEmergencyManager();

        severityBox.setSelectedItem(Severity.HIGH);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        JPanel fields = form(
                "Your name", nameField,
                "Contact number", contactField,
                "Area", zoneBox,
                "Street or landmark", streetField,
                "Type", typeBox,
                "Severity", severityBox,
                "Injured people", patientsSpinner,
                "What happened?", scroll(descriptionArea));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(button("Cancel", this::dispose));
        buttons.add(button("Submit report", this::submitReport));

        JPanel content = new JPanel(new BorderLayout());
        content.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        content.add(titled("Emergency details", fields), BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
    }

    public void submitReport() {
        Emergency[] created = new Emergency[1];
        boolean ok = perform(() -> {
            // Check the report itself before registering the reporter, so no reporter is saved for a bad report.
            if (streetField.getText().isBlank()) {
                throw new ValidationException("Enter the street or a nearby landmark.");
            }
            if (descriptionArea.getText().isBlank()) {
                throw new ValidationException("Describe what happened.");
            }
            Reporter reporter = authenticationManager.registerReporter(nameField.getText(), contactField.getText(),
                    "Public");
            Location zone = (Location) zoneBox.getSelectedItem();
            Location location = new Location(streetField.getText().trim() + ", " + zone.getAddress(),
                    zone.getLatitude(), zone.getLongitude());
            created[0] = emergencyManager.reportEmergency(reporter, location,
                    (EmergencyType) typeBox.getSelectedItem(), (Severity) severityBox.getSelectedItem(),
                    descriptionArea.getText(), (Integer) patientsSpinner.getValue());
        }, null);
        if (ok) {
            showIncidentId(created[0].getIncidentId());
        }
    }

    public void showIncidentId(String incidentId) {
        showInfo("Your emergency has been reported.\n\nIncident ID: " + incidentId
                + "\n\nAn emergency operator will review it now. Keep your phone nearby.");
        dispose();
    }

    @Override
    protected void refresh() {
        // The form is closed after a successful report.
    }
}
