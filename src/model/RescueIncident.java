package model;

import exception.InvalidDataException;

import java.util.ArrayList;

/**
 * One reported wildlife incident.
 */
public class RescueIncident {

    private String incidentId;
    private Animal animal;
    private String location;
    private RiskLevel locationRisk;
    private int numberOfAnimals;
    private boolean immediateDanger;
    private ArrayList<Equipment> requiredEquipment;
    private Reporter reporter;

    private int priorityScore;
    private PriorityLevel priorityLevel;
    private IncidentStatus status;
    private RescueTeam assignedTeam;
    private RescueCoordinator assignedBy;

    public RescueIncident(String incidentId, Animal animal, String location, RiskLevel locationRisk,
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
        if (locationRisk == null) {
            throw new InvalidDataException("Location risk is missing.");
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
        this.locationRisk = locationRisk;
        this.numberOfAnimals = numberOfAnimals;
        this.immediateDanger = immediateDanger;
        this.requiredEquipment = (requiredEquipment == null) ? new ArrayList<>() : requiredEquipment;
        this.reporter = reporter;
        this.status = IncidentStatus.PENDING_ASSIGNMENT;   // every new incident starts here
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

    public RiskLevel getLocationRisk() {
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

    public PriorityLevel getPriorityLevel() {
        return priorityLevel;
    }

    public IncidentStatus getStatus() {
        return status;
    }

    public RescueTeam getAssignedTeam() {
        return assignedTeam;
    }

    public RescueCoordinator getAssignedBy() {
        return assignedBy;
    }

    // ---------- behaviour ----------

    /** The rescue skill a team needs is stored in the AnimalCondition enum. */
    public String getRequiredSkill() {
        return animal.getCondition().getRequiredSkill();
    }

    public void setPriority(int score, PriorityLevel level) throws InvalidDataException {
        if (score < 0 || level == null) {
            throw new InvalidDataException("Invalid priority information: score " + score + ", level " + level + ".");
        }
        this.priorityScore = score;
        this.priorityLevel = level;
    }

    public void setStatus(IncidentStatus status) throws InvalidDataException {
        if (status == null) {
            throw new InvalidDataException("Incident status is missing.");
        }
        this.status = status;
    }

    public void assignTeam(RescueTeam team, RescueCoordinator coordinator) {
        this.assignedTeam = team;
        this.assignedBy = coordinator;
        this.status = IncidentStatus.ASSIGNED;
    }

    /** Returns this object as one line of the CSV file. */
    public String toCsv() {
        ArrayList<String> equipmentNames = new ArrayList<>();
        for (Equipment item : requiredEquipment) {
            equipmentNames.add(item.getName());
        }
        String teamId = (assignedTeam == null) ? "" : assignedTeam.getTeamId();
        String coordinatorId = (assignedBy == null) ? "" : assignedBy.getStaffId();
        String coordinatorName = (assignedBy == null) ? "" : assignedBy.getName();
        String level = (priorityLevel == null) ? "" : priorityLevel.toString();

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
