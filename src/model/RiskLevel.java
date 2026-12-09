package model;

import exception.InvalidDataException;

/**
 * How risky the location of an incident is. Each level stores its priority points.
 */
public enum RiskLevel {
    LOW("Low", 1),
    MEDIUM("Medium", 2),
    HIGH("High", 3);

    private final String label;
    private final int priorityPoints;

    RiskLevel(String label, int priorityPoints) {
        this.label = label;
        this.priorityPoints = priorityPoints;
    }

    public int getPriorityPoints() {
        return priorityPoints;
    }

    public static RiskLevel fromText(String text) throws InvalidDataException {
        if (text != null) {
            for (RiskLevel level : values()) {
                if (level.label.equalsIgnoreCase(text.trim()) || level.name().equalsIgnoreCase(text.trim())) {
                    return level;
                }
            }
        }
        throw new InvalidDataException("Invalid location risk: " + text + ". Use Low, Medium or High.");
    }

    @Override
    public String toString() {
        return label;
    }
}
