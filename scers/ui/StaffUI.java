package scers.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

import scers.user.AuthenticationManager;
import scers.user.StaffUser;

/**
 * Base class for the windows staff use after signing in. It adds the
 * "signed in as" bar and signs the user out when the window closes.
 *
 * @param <U> the kind of staff user this window is for
 */
public abstract class StaffUI<U extends StaffUser> extends BaseUI {

    private static final long serialVersionUID = 1L;

    protected final U user;
    private final AuthenticationManager authenticationManager;

    protected StaffUI(String title, U user, AuthenticationManager authenticationManager, int width, int height) {
        super(title, width, height);
        this.user = user;
        this.authenticationManager = authenticationManager;

        JLabel signedIn = new JLabel("Signed in as " + user.getName() + "  |  " + title);
        signedIn.setFont(signedIn.getFont().deriveFont(Font.BOLD, 13f));
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        header.add(signedIn, BorderLayout.WEST);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.add(button("Refresh", this::refresh));
        actions.add(button("Sign out", this::dispose));
        header.add(actions, BorderLayout.EAST);
        getContentPane().add(header, BorderLayout.NORTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                authenticationManager.logout(user);
            }
        });
    }

    protected void setContent(JComponent content) {
        content.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        getContentPane().add(content, BorderLayout.CENTER);
    }

    protected AuthenticationManager getAuthenticationManager() {
        return authenticationManager;
    }
}
