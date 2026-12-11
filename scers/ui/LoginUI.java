package scers.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import scers.SmartRescueSystem;
import scers.common.NotFoundException;
import scers.common.ValidationException;
import scers.dispatch.AmbulanceTeam;
import scers.hospital.HospitalStaff;
import scers.user.EmergencyOperator;
import scers.user.StaffUser;

/** Staff sign-in. Opens the operator, ambulance team or hospital window for the signed-in user. */
public class LoginUI extends BaseUI {

    private static final long serialVersionUID = 1L;

    private final SmartRescueSystem system;
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel errorLabel = new JLabel(" ");

    public LoginUI(SmartRescueSystem system) {
        super("Staff Sign In", 400, 230);
        this.system = system;
        errorLabel.setForeground(new Color(0xB00020));
        passwordField.addActionListener(e -> submitCredentials());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(button("Cancel", this::dispose));
        buttons.add(button("Sign in", this::submitCredentials));

        JPanel content = new JPanel(new BorderLayout(0, 6));
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
        content.add(form("Username", usernameField, "Password", passwordField), BorderLayout.NORTH);
        content.add(errorLabel, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);
        getRootPane().setDefaultButton((javax.swing.JButton) buttons.getComponent(1));
    }

    public void submitCredentials() {
        StaffUser user;
        try {
            user = system.getAuthenticationManager().login(usernameField.getText(),
                    new String(passwordField.getPassword()));
        } catch (ValidationException e) {
            showError(e.getMessage());
            return;
        }
        try {
            openWindowFor(user);
            dispose();
        } catch (NotFoundException e) {
            system.getAuthenticationManager().logout(user);
            showError(e.getMessage());
        }
    }

    /** Each kind of staff user gets its own window. */
    private void openWindowFor(StaffUser user) throws NotFoundException {
        if (user instanceof EmergencyOperator) {
            new OperatorConsoleUI((EmergencyOperator) user, system).setVisible(true);
        } else if (user instanceof AmbulanceTeam) {
            new AmbulanceTeamUI((AmbulanceTeam) user, system).setVisible(true);
        } else if (user instanceof HospitalStaff) {
            new HospitalPortalUI((HospitalStaff) user, system).setVisible(true);
        } else {
            throw new NotFoundException("There is no window for this kind of user.");
        }
    }

    /** Shown on the form itself rather than in a pop-up, and the password is cleared. */
    @Override
    public void showError(String message) {
        errorLabel.setText(message);
        passwordField.setText("");
        passwordField.requestFocusInWindow();
    }

    @Override
    protected void refresh() {
        errorLabel.setText(" ");
    }
}
