package scers.hospital;

public enum Specialty {
    TRAUMA("Trauma"),
    CARDIAC("Cardiac"),
    BURNS("Burns"),
    PAEDIATRIC("Paediatric"),
    GENERAL("General");

    private final String label;

    Specialty(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
