package scers.emergency;

public enum EmergencyType {
    ROAD_ACCIDENT("Road accident"),
    FIRE("Fire"),
    MEDICAL("Medical"),
    OTHER("Other");

    private final String label;

    EmergencyType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
