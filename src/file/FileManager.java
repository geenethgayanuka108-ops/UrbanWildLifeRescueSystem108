package file;

import exception.FileOperationException;
import exception.InvalidDataException;
import model.Animal;
import model.AnimalType;
import model.Equipment;
import model.IncidentStatus;
import model.PriorityLevel;
import model.Reporter;
import model.RescueCoordinator;
import model.RescueIncident;
import model.RescueTeam;
import model.RiskLevel;
import model.TeamStatus;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;

/**
 * Reads and writes all the files of the system:
 * teams.csv, incidents.csv, the rescue report and the log file.
 */
public class FileManager {

    private static final String TEAM_HEADER =
            "teamId,members,animalTypes,skills,equipment,status,maxIncidents,currentWorkload";
    private static final String INCIDENT_HEADER =
            "incidentId,animalType,condition,location,locationRisk,numberOfAnimals,immediateDanger,"
                    + "requiredEquipment,reporterName,reporterContact,reporterIsStaff,priorityScore,priorityLevel,"
                    + "status,assignedTeamId,coordinatorId,coordinatorName";

    private String teamFile;
    private String incidentFile;
    private String reportFile;
    private String logFile;

    public FileManager(String teamFile, String incidentFile, String reportFile, String logFile) {
        this.teamFile = teamFile;
        this.incidentFile = incidentFile;
        this.reportFile = reportFile;
        this.logFile = logFile;
    }

    // =========================================================== LOADING

    /** Reads every team from teams.csv. If the file does not exist yet, an empty list is returned. */
    public ArrayList<RescueTeam> loadTeams() throws FileOperationException, InvalidDataException {
        ArrayList<RescueTeam> teams = new ArrayList<>();
        File file = new File(teamFile);
        if (!file.exists()) {
            return teams;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();          // skip the header line
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 8) {
                    throw new InvalidDataException("Invalid CSV data in " + teamFile + " line " + lineNumber
                            + ": expected 8 values but found " + parts.length + ".");
                }
                try {
                    ArrayList<AnimalType> types = new ArrayList<>();
                    for (String typeText : splitList(parts[2])) {
                        types.add(AnimalType.fromText(typeText));
                    }
                    RescueTeam team = new RescueTeam(parts[0], splitList(parts[1]), types,
                            splitList(parts[3]), toEquipment(parts[4]), TeamStatus.fromText(parts[5]),
                            toNumber(parts[6]));
                    team.setCurrentWorkload(toNumber(parts[7]));
                    for (RescueTeam existing : teams) {
                        if (existing.getTeamId().equals(team.getTeamId())) {
                            throw new InvalidDataException("Duplicate team ID " + team.getTeamId() + ".");
                        }
                    }
                    teams.add(team);
                } catch (InvalidDataException e) {
                    throw new InvalidDataException("Invalid CSV data in " + teamFile + " line " + lineNumber
                            + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new FileOperationException("Could not read " + teamFile + ": " + e.getMessage());
        }
        return teams;
    }

    /**
     * Reads every incident from incidents.csv.
     * The teams are needed to link each incident to the team that was assigned to it.
     */
    public ArrayList<RescueIncident> loadIncidents(ArrayList<RescueTeam> teams)
            throws FileOperationException, InvalidDataException {
        ArrayList<RescueIncident> incidents = new ArrayList<>();
        File file = new File(incidentFile);
        if (!file.exists()) {
            return incidents;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine();          // skip the header line
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(",", -1);
                if (parts.length != 17) {
                    throw new InvalidDataException("Invalid CSV data in " + incidentFile + " line " + lineNumber
                            + ": expected 17 values but found " + parts.length + ".");
                }
                try {
                    RescueIncident incident = readIncident(parts, teams);
                    for (RescueIncident existing : incidents) {
                        if (existing.getIncidentId().equals(incident.getIncidentId())) {
                            throw new InvalidDataException("Duplicate incident ID " + incident.getIncidentId() + ".");
                        }
                    }
                    incidents.add(incident);
                } catch (InvalidDataException e) {
                    throw new InvalidDataException("Invalid CSV data in " + incidentFile + " line " + lineNumber
                            + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new FileOperationException("Could not read " + incidentFile + ": " + e.getMessage());
        }
        return incidents;
    }

    /** Turns the 17 values of one CSV line into a RescueIncident object. */
    private RescueIncident readIncident(String[] parts, ArrayList<RescueTeam> teams) throws InvalidDataException {
        Animal animal = Animal.createAnimal(parts[1], parts[2]);
        Reporter reporter = new Reporter(parts[8], parts[9], toYesNo(parts[10]));
        RescueIncident incident = new RescueIncident(parts[0], animal, parts[3], RiskLevel.fromText(parts[4]),
                toNumber(parts[5]), toYesNo(parts[6]), toEquipment(parts[7]), reporter);

        if (!parts[12].isEmpty()) {
            incident.setPriority(toNumber(parts[11]), PriorityLevel.fromText(parts[12]));
        }

        String teamId = parts[14].trim();
        if (!teamId.isEmpty()) {
            RescueTeam team = null;
            for (RescueTeam t : teams) {
                if (t.getTeamId().equalsIgnoreCase(teamId)) {
                    team = t;
                }
            }
            if (team == null) {
                throw new InvalidDataException("Incident " + parts[0] + " is assigned to unknown team " + teamId + ".");
            }
            incident.assignTeam(team, new RescueCoordinator(parts[15], parts[16]));
        }
        incident.setStatus(IncidentStatus.fromText(parts[13]));
        return incident;
    }

    // =========================================================== SAVING

    /** Adds one new incident to the end of incidents.csv. */
    public synchronized void saveIncident(RescueIncident incident) throws FileOperationException {
        File file = new File(incidentFile);
        boolean newFile = !file.exists() || file.length() == 0;
        createFolder(file);
        // true = append mode, so the existing lines are kept
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            if (newFile) {
                writer.write(INCIDENT_HEADER);
                writer.newLine();
            }
            writer.write(incident.toCsv());
            writer.newLine();
        } catch (IOException e) {
            throw new FileOperationException("Could not save the incident to " + incidentFile + ": " + e.getMessage());
        }
    }

    /** Rewrites incidents.csv with all incidents (used after an assignment or status change). */
    public synchronized void saveAllIncidents(ArrayList<RescueIncident> incidents) throws FileOperationException {
        File file = new File(incidentFile);
        createFolder(file);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(INCIDENT_HEADER);
            writer.newLine();
            for (RescueIncident incident : incidents) {
                writer.write(incident.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new FileOperationException("Could not save incidents to " + incidentFile + ": " + e.getMessage());
        }
    }

    /** Rewrites teams.csv with all teams. */
    public synchronized void saveAllTeams(ArrayList<RescueTeam> teams) throws FileOperationException {
        File file = new File(teamFile);
        createFolder(file);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(TEAM_HEADER);
            writer.newLine();
            for (RescueTeam team : teams) {
                writer.write(team.toCsv());
                writer.newLine();
            }
        } catch (IOException e) {
            throw new FileOperationException("Could not save teams to " + teamFile + ": " + e.getMessage());
        }
    }

    /** Writes the rescue report text to its own file. */
    public void writeReport(String report) throws FileOperationException {
        File file = new File(reportFile);
        createFolder(file);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write(report);
        } catch (IOException e) {
            throw new FileOperationException("Could not write the report to " + reportFile + ": " + e.getMessage());
        }
    }

    /** Adds one line with the date and time to the log file. A log failure does not stop the program. */
    public synchronized void writeLog(String message) {
        File file = new File(logFile);
        createFolder(file);
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, true))) {
            writer.write(LocalDateTime.now().withNano(0) + "  " + message);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Warning: could not write to the log file.");
        }
    }

    // =========================================================== HELPERS

    /** Creates the data folder if it does not exist yet. */
    private void createFolder(File file) {
        File folder = file.getAbsoluteFile().getParentFile();
        if (folder != null && !folder.exists()) {
            folder.mkdirs();
        }
    }

    /** "Nimal;Kasun" becomes a list ["Nimal", "Kasun"]. */
    private ArrayList<String> splitList(String text) {
        ArrayList<String> list = new ArrayList<>();
        for (String item : text.split(";")) {
            if (!item.trim().isEmpty()) {
                list.add(item.trim());
            }
        }
        return list;
    }

    private ArrayList<Equipment> toEquipment(String text) throws InvalidDataException {
        ArrayList<Equipment> list = new ArrayList<>();
        for (String name : splitList(text)) {
            list.add(new Equipment(name));
        }
        return list;
    }

    private int toNumber(String text) throws InvalidDataException {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException("'" + text + "' is not a whole number.");
        }
    }

    private boolean toYesNo(String text) throws InvalidDataException {
        if (text.trim().equalsIgnoreCase("Yes")) {
            return true;
        } else if (text.trim().equalsIgnoreCase("No")) {
            return false;
        }
        throw new InvalidDataException("'" + text + "' must be Yes or No.");
    }
}