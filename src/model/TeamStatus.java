package model;

import exception.InvalidDataException;

/**
 * The current status of a rescue team.
 */
public enum TeamStatus {
    AVAILABLE("Available"),
    ASSIGNED("Assigned"),
    UNAVAILABLE("Unavailable");

    private final String label;

    TeamStatus(String label) {
        this.label = label;
    }

    public static TeamStatus fromText(String text) throws InvalidDataException {
        if (text != null) {
            for (TeamStatus status : values()) {
                if (status.label.equalsIgnoreCase(text.trim()) || status.name().equalsIgnoreCase(text.trim())) {
                    return status;
                }
            }
        }
        throw new InvalidDataException("Invalid team status: " + text + ". Use Available, Assigned or Unavailable.");
    }

    @Override
    public String toString() {
        return label;
    }
}
