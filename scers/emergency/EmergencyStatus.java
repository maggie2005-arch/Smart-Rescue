package scers.emergency;

/** The statuses of an emergency, declared in the only order they may happen. */
public enum EmergencyStatus {
    REPORTED("Reported"),
    VERIFIED("Verified"),
    RESPONDING("Responding"),
    ON_SCENE("On Scene"),
    RESOLVED("Resolved"),
    CLOSED("Closed");

    private final String label;

    EmergencyStatus(String label) {
        this.label = label;
    }

    /** The next status in the lifecycle, or null after Closed. */
    public EmergencyStatus next() {
        int nextIndex = ordinal() + 1;
        return nextIndex < values().length ? values()[nextIndex] : null;
    }

    @Override
    public String toString() {
        return label;
    }
}
