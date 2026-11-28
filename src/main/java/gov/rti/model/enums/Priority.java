package gov.rti.model.enums;

public enum Priority {
    HIGH(3, "High Priority", "#DC2626"),
    MEDIUM(2, "Medium Priority", "#D97706"),
    LOW(1, "Low Priority", "#2563EB");

    private final int weight;
    private final String label;
    private final String colorCode;

    Priority(int weight, String label, String colorCode) {
        this.weight = weight;
        this.label = label;
        this.colorCode = colorCode;
    }

    public int getWeight() {
        return weight;
    }

    public String getLabel() {
        return label;
    }

    public String getColorCode() {
        return colorCode;
    }
}
