package scers;

import java.nio.file.Path;
import java.nio.file.Paths;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import scers.common.DataAccessException;
import scers.ui.MainMenuUI;

/**
 * Starts SmartRescue 2027. Data files are read from the "data" folder in the
 * working directory, or from the folder given as the first argument.
 */
public final class SmartRescueApp {

    private SmartRescueApp() {
    }

    public static void main(String[] args) {
        Path dataFolder = Paths.get(args.length > 0 ? args[0] : "data");
        SwingUtilities.invokeLater(() -> start(dataFolder));
    }

    private static void start(Path dataFolder) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // The default look and feel is used if the system one is unavailable.
        }
        try {
            SmartRescueSystem system = SmartRescueSystem.load(dataFolder);
            new MainMenuUI(system).setVisible(true);
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(null, "SmartRescue could not start.\n" + e.getMessage(),
                    "SmartRescue 2027", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
