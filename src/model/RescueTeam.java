package model;

import exception.InvalidDataException;
import exception.TeamUnavailableException;

import java.util.ArrayList;

/**
 * A rescue team and its profile.
 */
public class RescueTeam implements CsvSerializable {

    public static final String[] CATEGORIES = {"Bird", "Reptile", "Mammal"};
    public static final String[] STATUSES = {"Available", "Assigned", "Unavailable"};

    private String teamId;
    private ArrayList<String> members;
    private ArrayList<String> animalCategories;
    private ArrayList<String> skills;
    private ArrayList<Equipment> equipment;
    private String status;
    private int maxIncidents;
    private int currentWorkload;

    public RescueTeam(String teamId, ArrayList<String> members, ArrayList<String> animalCategories,
                      ArrayList<String> skills, ArrayList<Equipment> equipment,
                      String status, int maxIncidents) throws InvalidDataException {
        if (teamId == null || teamId.trim().isEmpty()) {
            throw new InvalidDataException("Team ID must not be empty.");
        }
        if (members == null || members.isEmpty()) {
            throw new InvalidDataException("Team " + teamId + " must have at least one member.");
        }
        if (animalCategories == null || animalCategories.isEmpty()) {
            throw new InvalidDataException("Team " + teamId + " must handle at least one animal category.");
        }
        if (maxIncidents < 1) {
            throw new InvalidDataException("Maximum number of incidents must be at least 1.");
        }
        this.teamId = teamId.trim().toUpperCase();
        this.members = members;
        this.animalCategories = new ArrayList<>();
        for (String category : animalCategories) {
            this.animalCategories.add(checkCategory(category));
        }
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

    public ArrayList<String> getAnimalCategories() {
        return animalCategories;
    }

    public ArrayList<String> getSkills() {
        return skills;
    }

    public ArrayList<Equipment> getEquipment() {
        return equipment;
    }

    public String getStatus() {
        return status;
    }

    public int getMaxIncidents() {
        return maxIncidents;
    }

    public int getCurrentWorkload() {
        return currentWorkload;
    }

    public void setStatus(String status) throws InvalidDataException {
        if (status != null) {
            for (String allowed : STATUSES) {
                if (allowed.equalsIgnoreCase(status.trim())) {
                    this.status = allowed;
                    return;
                }
            }
        }
        throw new InvalidDataException("Invalid team status: " + status + ". Use Available, Assigned or Unavailable.");
    }

    /** Used when a team is loaded from the CSV file. */
    public void setCurrentWorkload(int currentWorkload) throws InvalidDataException {
        if (currentWorkload < 0 || currentWorkload > maxIncidents) {
            throw new InvalidDataException("Workload of team " + teamId + " must be between 0 and " + maxIncidents + ".");
        }
        this.currentWorkload = currentWorkload;
    }

    // ---------- checks used by TeamMatcher ----------

    public boolean canHandle(String category) {
        for (String handled : animalCategories) {
            if (handled.equalsIgnoreCase(category)) {
                return true;
            }
        }
        return false;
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
        return !status.equals("Unavailable") && currentWorkload < maxIncidents;
    }

    // ---------- workload ----------

    public void addIncident() throws TeamUnavailableException {
        if (!hasCapacity()) {
            throw new TeamUnavailableException("Team " + teamId + " cannot take another incident.");
        }
        currentWorkload++;
        status = "Assigned";
    }

    public void removeIncident() {
        if (currentWorkload > 0) {
            currentWorkload--;
        }
        if (currentWorkload == 0 && status.equals("Assigned")) {
            status = "Available";
        }
    }

    private String checkCategory(String category) throws InvalidDataException {
        for (String allowed : CATEGORIES) {
            if (allowed.equalsIgnoreCase(category.trim())) {
                return allowed;
            }
        }
        throw new InvalidDataException("Invalid animal category: " + category + ". Use Bird, Reptile or Mammal.");
    }

    @Override
    public String toCsv() {
        ArrayList<String> equipmentNames = new ArrayList<>();
        for (Equipment item : equipment) {
            equipmentNames.add(item.getName());
        }
        return teamId + ","
                + String.join(";", members) + ","
                + String.join(";", animalCategories) + ","
                + String.join(";", skills) + ","
                + String.join(";", equipmentNames) + ","
                + status + ","
                + maxIncidents + ","
                + currentWorkload;
    }

    @Override
    public String toString() {
        return teamId + " | " + status + " | Workload " + currentWorkload + "/" + maxIncidents
                + " | Handles: " + String.join(", ", animalCategories)
                + " | Skills: " + String.join(", ", skills)
                + " | Equipment: " + equipment;
    }
}