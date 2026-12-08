package model;

import exception.InvalidDataException;

import java.util.ArrayList;

/**
 * One reported wildlife incident.
 */
public class RescueIncident implements CsvSerializable {

    public static final String[] RISK_LEVELS = {"Low", "Medium", "High"};
    public static final String[] PRIORITY_LEVELS = {"Critical", "High", "Medium", "Low"};
    public static final String[] STATUSES = {"Pending Assignment", "Assigned", "In Progress", "Completed"};

    private String incidentId;
    private Animal animal;
    private String location;
    private String locationRisk;
    private int numberOfAnimals;
    private boolean immediateDanger;
    private ArrayList<Equipment> requiredEquipment;
    private Reporter reporter;

    private int priorityScore;
    private String priorityLevel;
    private String status;
    private RescueTeam assignedTeam;
    private RescueCoordinator assignedBy;

    public RescueIncident(String incidentId, Animal animal, String location, String locationRisk,
                          int numberOfAnimals, boolean immediateDanger,
                          ArrayList<Equipment> requiredEquipment, Reporter reporter) throws InvalidDataException {
        if (incidentId == null || incidentId.trim().isEmpty()) {
            throw new InvalidDataException("Incident ID must not be empty.");
        }
        if (animal == null) {
            throw new InvalidDataException("Animal details are missing.");
        }
        if (location == null || location.trim().isEmpty()) {
            throw new InvalidDataException("Location is missing.");
        }
        if (numberOfAnimals < 1) {
            throw new InvalidDataException("Number of animals must be at least 1.");
        }
        if (reporter == null) {
            throw new InvalidDataException("Reporter details are missing.");
        }
        this.incidentId = incidentId.trim().toUpperCase();
        this.animal = animal;
        this.location = location.trim();
        this.locationRisk = checkValue(locationRisk, RISK_LEVELS, "location risk");
        this.numberOfAnimals = numberOfAnimals;
        this.immediateDanger = immediateDanger;
        this.requiredEquipment = (requiredEquipment == null) ? new ArrayList<>() : requiredEquipment;
        this.reporter = reporter;
        this.status = "Pending Assignment";   // every new incident starts here
    }

    // ---------- getters ----------

    public String getIncidentId() {
        return incidentId;
    }

    public Animal getAnimal() {
        return animal;
    }

    public String getLocation() {
        return location;
    }

    public String getLocationRisk() {
        return locationRisk;
    }

    public int getNumberOfAnimals() {
        return numberOfAnimals;
    }

    public boolean isImmediateDanger() {
        return immediateDanger;
    }

    public ArrayList<Equipment> getRequiredEquipment() {
        return requiredEquipment;
    }

    public Reporter getReporter() {
        return reporter;
    }

    public int getPriorityScore() {
        return priorityScore;
    }

    public String getPriorityLevel() {
        return priorityLevel;
    }

    public String getStatus() {
        return status;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public RescueCoordinator getAssignedBy() {
        return assignedBy;
    }

    // ---------- behaviour ----------

    /** The rescue skill a team needs depends on the animal's condition. */
    public String getRequiredSkill() {
        switch (animal.getCondition()) {
            case "Injured":
                return "First Aid";
            case "Trapped":
                return "Extraction";
            case "Displaced":
                return "Relocation";
            default:
                return "Care";      // Abandoned
        }
    }

    public void setPriority(int score, String level) throws InvalidDataException {
        if (score < 0) {
            throw new InvalidDataException("Invalid priority information: score cannot be negative.");
        }
        this.priorityLevel = checkValue(level, PRIORITY_LEVELS, "priority level");
        this.priorityScore = score;
    }

    public void setStatus(String status) throws InvalidDataException {
        this.status = checkValue(status, STATUSES, "incident status");
    }

    public void assignTeam(RescueTeam team, RescueCoordinator coordinator) {
        this.assignedTeam = team;
        this.assignedBy = coordinator;
        this.status = "Assigned";
    }

    /** Returns the allowed value with standard spelling, or throws if the value is not allowed. */
    private String checkValue(String value, String[] allowedValues, String fieldName) throws InvalidDataException {
        if (value != null) {
            for (String allowed : allowedValues) {
                if (allowed.equalsIgnoreCase(value.trim())) {
                    return allowed;
                }
            }
        }
        throw new InvalidDataException("Invalid " + fieldName + ": " + value
                + ". Use " + String.join(", ", allowedValues) + ".");
    }

    @Override
    public String toCsv() {
        ArrayList<String> equipmentNames = new ArrayList<>();
        for (Equipment item : requiredEquipment) {
            equipmentNames.add(item.getName());
        }
        String teamId = (assignedTeam == null) ? "" : assignedTeam.getTeamId();
        String coordinatorId = (assignedBy == null) ? "" : assignedBy.getStaffId();
        String coordinatorName = (assignedBy == null) ? "" : assignedBy.getName();
        String level = (priorityLevel == null) ? "" : priorityLevel;

        return incidentId + ","
                + animal.getCategory() + ","
                + animal.getCondition() + ","
                + location + ","
                + locationRisk + ","
                + numberOfAnimals + ","
                + (immediateDanger ? "Yes" : "No") + ","
                + String.join(";", equipmentNames) + ","
                + reporter.getName() + ","
                + reporter.getContactDetails() + ","
                + (reporter.isStaffMember() ? "Yes" : "No") + ","
                + priorityScore + ","
                + level + ","
                + status + ","
                + teamId + ","
                + coordinatorId + ","
                + coordinatorName;
    }

    @Override
    public String toString() {
        String team = (assignedTeam == null) ? "None" : assignedTeam.getTeamId();
        return incidentId + " | " + animal + " x" + numberOfAnimals + " | " + location
                + " | Priority: " + priorityLevel + " (" + priorityScore + ")"
                + " | Status: " + status + " | Team: " + team;
    }
}