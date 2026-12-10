package model;

import exception.InvalidDataException;

/**
 * The coordinator who assigns rescue teams to incidents.
 */
public class RescueCoordinator {

    private String staffId;
    private String name;

    public RescueCoordinator(String staffId, String name) throws InvalidDataException {
        if (staffId == null || staffId.trim().isEmpty()) {
            throw new InvalidDataException("Coordinator staff ID must not be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Coordinator name must not be empty.");
        }
        this.staffId = staffId.trim();
        this.name = name.trim();
    }

    public String getStaffId() {
        return staffId;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + staffId + ")";
    }
}
