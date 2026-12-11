package scers.ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import scers.SmartRescueSystem;

/** The first window: the public reports emergencies here, and staff sign in. */
public class MainMenuUI extends BaseUI {

    private static final long serialVersionUID = 1L;

    private final SmartRescueSystem system;

    public MainMenuUI(SmartRescueSystem system) {
        super("Home", 460, 340);
        this.system = system;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("SmartRescue 2027", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        JLabel subtitle = new JLabel("Smart City Emergency Response System", SwingConstants.CENTER);

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.add(title);
        heading.add(subtitle);

        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 10));
        buttons.add(button("Report an emergency", () -> new ReportEmergencyUI(system).setVisible(true)));
        buttons.add(button("Staff sign in", () -> new LoginUI(system).setVisible(true)));
        buttons.add(button("Exit", () -> System.exit(0)));

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBorder(BorderFactory.createEmptyBorder(24, 40, 24, 40));
        content.add(heading, BorderLayout.NORTH);
        content.add(buttons, BorderLayout.CENTER);
        setContentPane(content);
    }

    public SmartRescueSystem getSystem() {
        return system;
    }

    @Override
    protected void refresh() {
        // Nothing on this window changes.
    }
}
