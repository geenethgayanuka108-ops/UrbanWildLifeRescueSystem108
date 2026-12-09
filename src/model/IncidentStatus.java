package model;

import exception.InvalidDataException;

/**
 * The stages an incident goes through:
 * Pending Assignment -> Assigned -> In Progress -> Completed.
 */
public enum IncidentStatus {
    PENDING_ASSIGNMENT("Pending Assignment"),
    ASSIGNED("Assigned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed");

    private final String label;

    IncidentStatus(String label) {
        this.label = label;
    }

    /**
     * Returns the status a rescue team may move the incident to next,
     * or null if the team cannot change it (not assigned yet, or already completed).
     */
    public IncidentStatus next() {
        switch (this) {
            case ASSIGNED:
                return IN_PROGRESS;
            case IN_PROGRESS:
                return COMPLETED;
            default:
                return null;
        }
    }

    public static IncidentStatus fromText(String text) throws InvalidDataException {
        if (text != null) {
            for (IncidentStatus status : values()) {
                if (status.label.equalsIgnoreCase(text.trim()) || status.name().equalsIgnoreCase(text.trim())) {
                    return status;
                }
            }
        }
        throw new InvalidDataException("Invalid incident status: " + text + ".");
    }

    @Override
    public String toString() {
        return label;
    }
}
