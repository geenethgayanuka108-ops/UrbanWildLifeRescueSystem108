package model;

import exception.InvalidDataException;
import exception.TeamUnavailableException;

import java.util.ArrayList;

/**
 * A rescue team and its profile.
 */
public class RescueTeam {

    private String teamId;
    private ArrayList<String> members;
    private ArrayList<AnimalType> animalTypes;
    private ArrayList<String> skills;
    private ArrayList<Equipment> equipment;
    private TeamStatus status;
    private int maxIncidents;
    private int currentWorkload;

    public RescueTeam(String teamId, ArrayList<String> members, ArrayList<AnimalType> animalTypes,
                      ArrayList<String> skills, ArrayList<Equipment> equipment,
                      TeamStatus status, int maxIncidents) throws InvalidDataException {
        if (teamId == null || teamId.trim().isEmpty()) {
            throw new InvalidDataException("Team ID must not be empty.");
        }
        if (members == null || members.isEmpty()) {
            throw new InvalidDataException("Team " + teamId + " must have at least one member.");
        }
        if (animalTypes == null || animalTypes.isEmpty()) {
            throw new InvalidDataException("Team " + teamId + " must handle at least one animal type.");
        }
        if (maxIncidents < 1) {
            throw new InvalidDataException("Maximum number of incidents must be at least 1.");
        }
        this.teamId = teamId.trim().toUpperCase();
        this.members = members;
        this.animalTypes = animalTypes;
        this.skills = (skills == null) ? new ArrayList<>() : skills;
        this.equipment = (equipment == null) ? new ArrayList<>() : equipment;
        setStatus(status);
        this.maxIncidents = maxIncidents;
        this.currentWorkload = 0;
    }

    // ---------- getters and setters ----------

    public String getTeamId() {
        return teamId;
    }

    public ArrayList<String> getMembers() {
        return members;
    }

    public ArrayList<AnimalType> getAnimalTypes() {
        return animalTypes;
    }

    public ArrayList<String> getSkills() {
        return skills;
    }

    public ArrayList<Equipment> getEquipment() {
        return equipment;
    }

    public TeamStatus getStatus() {
        return status;
    }

    public int getMaxIncidents() {
        return maxIncidents;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    public void setStatus(TeamStatus status) throws InvalidDataException {
        if (status == null) {
            throw new InvalidDataException("Team status is missing.");
        }
        this.status = status;
    }

    /** Used when a team is loaded from the CSV file. */
    public void setCurrentWorkload(int currentWorkload) throws InvalidDataException {
        if (currentWorkload < 0 || currentWorkload > maxIncidents) {
            throw new InvalidDataException("Workload of team " + teamId + " must be between 0 and " + maxIncidents + ".");
        }
        this.currentWorkload = currentWorkload;
    }

    // ---------- checks used by TeamMatcher ----------

    public boolean canHandle(AnimalType type) {
        return animalTypes.contains(type);       // enums can be compared directly
    }

    public boolean hasSkill(String skill) {
        for (String teamSkill : skills) {
            if (teamSkill.equalsIgnoreCase(skill)) {
                return true;
            }
        }
        return false;
    }

    /** True if the team has every item in the required list. */
    public boolean hasEquipment(ArrayList<Equipment> required) {
        for (Equipment needed : required) {
            boolean found = false;
            for (Equipment item : equipment) {
                if (item.sameAs(needed)) {
                    found = true;
                }
            }
            if (!found) {
                return false;
            }
        }
        return true;
    }

    /** A team can take another incident if it is not Unavailable and is below its maximum. */
    public boolean hasCapacity() {
        return status != TeamStatus.UNAVAILABLE && currentWorkload < maxIncidents;
    }

    // ---------- workload ----------

    public void addIncident() throws TeamUnavailableException {
        if (!hasCapacity()) {
            throw new TeamUnavailableException("Team " + teamId + " cannot take another incident.");
        }
        currentWorkload++;
        status = TeamStatus.ASSIGNED;
    }

    public void removeIncident() {
        if (currentWorkload > 0) {
            currentWorkload--;
        }
        if (currentWorkload == 0 && status == TeamStatus.ASSIGNED) {
            status = TeamStatus.AVAILABLE;
        }
    }

    /** "Bird, Mammal" style text, used in toCsv() and toString(). */
    private String typesAsText(String separator) {
        ArrayList<String> names = new ArrayList<>();
        for (AnimalType type : animalTypes) {
            names.add(type.toString());
        }
        return String.join(separator, names);
    }

    /** Returns this object as one line of the CSV file. */
    public String toCsv() {
        ArrayList<String> equipmentNames = new ArrayList<>();
        for (Equipment item : equipment) {
            equipmentNames.add(item.getName());
        }
        return teamId + ","
                + String.join(";", members) + ","
                + typesAsText(";") + ","
                + String.join(";", skills) + ","
                + String.join(";", equipmentNames) + ","
                + status + ","
                + maxIncidents + ","
                + currentWorkload;
    }

    @Override
    public String toString() {
        return teamId + " | " + status + " | Workload " + currentWorkload + "/" + maxIncidents
                + " | Handles: " + typesAsText(", ")
                + " | Skills: " + String.join(", ", skills)
                + " | Equipment: " + equipment;
    }
}
