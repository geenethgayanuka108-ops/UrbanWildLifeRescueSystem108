package model;

import exception.InvalidDataException;

/**
 * The priority of an incident. The values are listed from most to least urgent,
 * so sorting by this enum puts Critical incidents first.
 */
public enum PriorityLevel {
    CRITICAL("Critical", 11),
    HIGH("High", 8),
    MEDIUM("Medium", 6),
    LOW("Low", 0);

    private final String label;
    private final int minimumScore;     // the lowest score that gives this level

    PriorityLevel(String label, int minimumScore) {
        this.label = label;
        this.minimumScore = minimumScore;
    }

    public int getMinimumScore() {
        return minimumScore;
    }

    /** Returns the first level (from Critical down) whose minimum score is reached. */
    public static PriorityLevel fromScore(int score) throws InvalidDataException {
        if (score < 0) {
            throw new InvalidDataException("Invalid priority information: score cannot be negative.");
        }
        for (PriorityLevel level : values()) {
            if (score >= level.minimumScore) {
                return level;
            }
        }
        return LOW;
    }

    public static PriorityLevel fromText(String text) throws InvalidDataException {
        if (text != null) {
            for (PriorityLevel level : values()) {
                if (level.label.equalsIgnoreCase(text.trim()) || level.name().equalsIgnoreCase(text.trim())) {
                    return level;
                }
            }
        }
        throw new InvalidDataException("Invalid priority level: " + text + ". Use Critical, High, Medium or Low.");
    }

    @Override
    public String toString() {
        return label;
    }
}
