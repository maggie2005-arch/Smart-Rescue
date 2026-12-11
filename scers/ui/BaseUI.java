package scers.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;

import scers.common.DataAccessException;
import scers.common.ScersException;

/**
 * Base class for every SmartRescue window. Error handling, messages and
 * layout helpers are written once here instead of in each window.
 */
public abstract class BaseUI extends JFrame {

    private static final long serialVersionUID = 1L;

    /** An action that may fail with one of SmartRescue's checked exceptions. */
    @FunctionalInterface
    protected interface Task {
        void run() throws ScersException;
    }

    protected BaseUI(String title, int width, int height) {
        super("SmartRescue 2027 - " + title);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(width, height);
        setMinimumSize(new Dimension(Math.min(width, 640), Math.min(height, 420)));
        setLocationRelativeTo(null);
    }

    /** Reloads what the window shows. Called after every successful action. */
    protected abstract void refresh();

    /**
     * Runs an action and handles its checked exceptions in one place.
     * Returns true if the action succeeded.
     */
    protected boolean perform(Task task, String successMessage) {
        try {
            task.run();
            refresh();
            if (successMessage != null) {
                showInfo(successMessage);
            }
            return true;
        } catch (DataAccessException e) {
            showError("Your change could not be saved.\n" + e.getMessage());
        } catch (ScersException e) {
            showError(e.getMessage());
        }
        return false;
    }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Cannot continue", JOptionPane.WARNING_MESSAGE);
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "SmartRescue 2027", JOptionPane.INFORMATION_MESSAGE);
    }

    protected boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Please confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    /** The row selected in a table, or null after telling the user to pick one. */
    protected <T> T selectedRow(JTable table, ListTableModel<T> model, String what) {
        int row = table.getSelectedRow();
        if (row < 0) {
            showError("Select " + what + " first.");
            return null;
        }
        return model.getRow(table.convertRowIndexToModel(row));
    }

    /** Lays out label and component pairs in two columns. */
    protected static JPanel form(Object... labelsAndComponents) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        for (int i = 0; i < labelsAndComponents.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            c.anchor = GridBagConstraints.NORTHWEST;
            panel.add(new JLabel(String.valueOf(labelsAndComponents[i])), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            panel.add((Component) labelsAndComponents[i + 1], c);
        }
        // An empty last row takes the spare height, so the fields stay at the top.
        c.gridy = labelsAndComponents.length / 2;
        c.weighty = 1;
        panel.add(new JPanel(), c);
        return panel;
    }

    protected static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    protected static JPanel titled(String title, JComponent content) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    protected static JScrollPane scroll(Component content) {
        return new JScrollPane(content);
    }

    protected static JTextArea readOnlyArea(int rows) {
        JTextArea area = new JTextArea(rows, 30);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        return area;
    }

    protected static JTable table(ListTableModel<?> model, boolean multipleSelection) {
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(22);
        table.setSelectionMode(multipleSelection ? ListSelectionModel.MULTIPLE_INTERVAL_SELECTION
                : ListSelectionModel.SINGLE_SELECTION);
        return table;
    }
}
