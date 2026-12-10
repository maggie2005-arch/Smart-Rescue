package scers.user;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * A user who signs in. Operators, ambulance teams and hospital staff all
 * inherit the username and password handling from this class.
 */
public abstract class StaffUser extends User {

    private final String username;
    private final String passwordHash;

    protected StaffUser(String userId, String name, String contactNumber, String username, String passwordHash) {
        super(userId, name, contactNumber);
        if (username == null || username.isBlank() || passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalArgumentException("A staff user needs a username and password.");
        }
        this.username = username.trim();
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean checkPassword(String password) {
        return password != null && passwordHash.equals(hashPassword(username, password));
    }

    /** Passwords are never stored in plain text: only a SHA-256 hash salted with the username. */
    public static String hashPassword(String username, String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest((username.trim().toLowerCase() + ":" + password)
                    .getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // Every Java platform must provide SHA-256, so this cannot normally happen.
            throw new IllegalStateException("SHA-256 is not available on this system.", e);
        }
    }
}
