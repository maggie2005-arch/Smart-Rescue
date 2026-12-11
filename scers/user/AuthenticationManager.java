package scers.user;

import java.util.HashMap;
import java.util.Map;

import scers.common.DataAccessException;
import scers.common.ValidationException;
import scers.data.UserRepository;

/** Signs staff in and out, and registers members of the public who report emergencies. */
public class AuthenticationManager {

    private static final String PHONE_PATTERN = "[+0-9 ()-]{6,20}";

    private final Map<String, StaffUser> activeSessions = new HashMap<>();
    private final UserRepository users;

    public AuthenticationManager(UserRepository users) {
        this.users = users;
    }

    public StaffUser login(String username, String password) throws ValidationException {
        if (username == null || username.isBlank() || password == null || password.isEmpty()) {
            throw new ValidationException("Enter your username and password.");
        }
        StaffUser user = users.findByUsername(username.trim());
        if (user == null || !user.checkPassword(password)) {
            throw new ValidationException("Incorrect username or password.");
        }
        activeSessions.put(user.getUsername(), user);
        return user;
    }

    public void logout(StaffUser user) {
        if (user != null) {
            activeSessions.remove(user.getUsername());
        }
    }

    public boolean isSignedIn(StaffUser user) {
        return user != null && activeSessions.containsKey(user.getUsername());
    }

    public Reporter registerReporter(String name, String contactNumber, String reporterType)
            throws ValidationException, DataAccessException {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Enter your name.");
        }
        if (contactNumber == null || !contactNumber.trim().matches(PHONE_PATTERN)) {
            throw new ValidationException("Enter a valid contact number (digits, spaces, +, - or brackets).");
        }
        Reporter reporter = new Reporter(users.nextId("R-", 4), name, contactNumber, reporterType);
        users.save(reporter);
        return reporter;
    }
}
