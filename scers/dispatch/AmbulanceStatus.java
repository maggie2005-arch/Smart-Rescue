package scers.dispatch;

public enum AmbulanceStatus {
    AVAILABLE("Available"),
    ASSIGNED("Assigned"),
    UNAVAILABLE("Unavailable");

    private final String label;

    AmbulanceStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
