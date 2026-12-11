package service;

import exception.FileOperationException;
import exception.InvalidDataException;
import exception.MissingEquipmentException;
import exception.RescueSystemException;
import exception.TeamUnavailableException;
import file.FileManager;
import model.Animal;
import model.Equipment;
import model.IncidentStatus;
import model.PriorityLevel;
import model.Reporter;
import model.RescueCoordinator;
import model.RescueIncident;
import model.RescueTeam;
import model.RiskLevel;

import java.util.ArrayList;

/**
 * The main controller of the system. It keeps the lists of incidents and teams,
 * uses PriorityCalculator and TeamMatcher, and asks FileManager to save every change.
 * The methods that change the lists are synchronized so that threads can use them safely.
 */
public class IncidentManager {

    private ArrayList<RescueIncident> incidents = new ArrayList<>();
    private ArrayList<RescueTeam> teams = new ArrayList<>();
    private PriorityCalculator priorityCalculator = new PriorityCalculator();
    private TeamMatcher teamMatcher = new TeamMatcher();
    private FileManager fileManager;
    private int nextIdNumber = 1;

    public IncidentManager(FileManager fileManager) {
        this.fileManager = fileManager;
    }

    /** Loads teams first, then incidents (incidents need the teams). */
    public synchronized void loadData() throws FileOperationException, InvalidDataException {
        teams = fileManager.loadTeams();
        incidents = fileManager.loadIncidents(teams);
        // continue numbering after the highest incident ID in the file
        for (RescueIncident incident : incidents) {
            updateNextIdNumber(incident.getIncidentId());
        }
        fileManager.writeLog("Loaded " + teams.size() + " teams and " + incidents.size() + " incidents.");
    }

    // =========================================================== INCIDENTS

    /** Creates a unique ID such as INC-0001, INC-0002 ... */
    public synchronized String generateIncidentId() {
        String id = String.format("INC-%04d", nextIdNumber);
        nextIdNumber++;
        return id;
    }

    /** Use case: Report Incident. Creates the incident, assesses its priority and saves it. */
    public RescueIncident reportIncident(Animal animal, String location, RiskLevel locationRisk,
                                         int numberOfAnimals, boolean immediateDanger,
                                         ArrayList<Equipment> requiredEquipment, Reporter reporter)
            throws RescueSystemException {
        RescueIncident incident = new RescueIncident(generateIncidentId(), animal, location, locationRisk,
                numberOfAnimals, immediateDanger, requiredEquipment, reporter);
        addIncident(incident);
        return incident;
    }

    /** Assesses the priority, checks for a duplicate ID, stores the incident and saves it to the file. */
    public void addIncident(RescueIncident incident) throws RescueSystemException {
        assessPriority(incident);    // not synchronized, so several threads can calculate at the same time

        synchronized (this) {        // only one thread at a time may change the list and the file
            for (RescueIncident existing : incidents) {
                if (existing.getIncidentId().equals(incident.getIncidentId())) {
                    throw new InvalidDataException("Duplicate incident ID " + incident.getIncidentId() + ".");
                }
            }
            fileManager.saveIncident(incident);    // save first: if saving fails, the list is not changed
            incidents.add(incident);
            updateNextIdNumber(incident.getIncidentId());
        }
        fileManager.writeLog("Incident " + incident.getIncidentId() + " reported, priority "
                + incident.getPriorityLevel() + ".");
    }

    /** Use case: Assess Incident Priority. */
    public void assessPriority(RescueIncident incident) throws InvalidDataException {
        int score = priorityCalculator.calculateScore(incident);
        PriorityLevel level = priorityCalculator.classify(score);
        incident.setPriority(score, level);
    }

    /** Use case: View Incident. */
    public synchronized RescueIncident findIncident(String incidentId) throws InvalidDataException {
        for (RescueIncident incident : incidents) {
            if (incident.getIncidentId().equalsIgnoreCase(incidentId.trim())) {
                return incident;
            }
        }
        throw new InvalidDataException("Incident " + incidentId + " was not found.");
    }

    /** Returns all incidents sorted Critical, High, Medium, Low (higher score first inside a level). */
    public synchronized ArrayList<RescueIncident> getIncidentsByPriority() {
        ArrayList<RescueIncident> sorted = new ArrayList<>(incidents);
        sorted.sort((a, b) -> {
            // enum order is CRITICAL, HIGH, MEDIUM, LOW, so ordinal() gives 0, 1, 2, 3
            int levelCompare = levelRank(a.getPriorityLevel()) - levelRank(b.getPriorityLevel());
            if (levelCompare != 0) {
                return levelCompare;
            }
            return b.getPriorityScore() - a.getPriorityScore();
        });
        return sorted;
    }

    // =========================================================== TEAMS

    /** Use case: Register Rescue Team. */
    public synchronized void registerTeam(RescueTeam team) throws RescueSystemException {
        for (RescueTeam existing : teams) {
            if (existing.getTeamId().equals(team.getTeamId())) {
                throw new InvalidDataException("Team ID " + team.getTeamId() + " already exists.");
            }
        }
        teams.add(team);
        try {
            fileManager.saveAllTeams(teams);
        } catch (FileOperationException e) {
            teams.remove(team);       // keep the list the same as the file
            throw e;
        }
        fileManager.writeLog("Team " + team.getTeamId() + " registered.");
    }

    public synchronized RescueTeam findTeam(String teamId) throws InvalidDataException {
        for (RescueTeam team : teams) {
            if (team.getTeamId().equalsIgnoreCase(teamId.trim())) {
                return team;
            }
        }
        throw new InvalidDataException("Team " + teamId + " was not found.");
    }

    public synchronized ArrayList<RescueTeam> getTeams() {
        return new ArrayList<>(teams);
    }

    // =========================================================== MATCHING AND ASSIGNING

    /** Use case: Search Available Teams. */
    public synchronized ArrayList<RescueTeam> searchAvailableTeams(String incidentId) throws InvalidDataException {
        RescueIncident incident = findIncident(incidentId);
        return teamMatcher.findSuitableTeams(incident, teams);
    }

    /** Use case: Assign Rescue Team. */
    public synchronized void assignTeam(String incidentId, String teamId, RescueCoordinator coordinator)
            throws RescueSystemException {
        RescueIncident incident = findIncident(incidentId);
        RescueTeam team = findTeam(teamId);

        if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
            throw new InvalidDataException("Incident " + incident.getIncidentId()
                    + " is already " + incident.getStatus() + ".");
        }
        if (!team.hasCapacity()) {
            throw new TeamUnavailableException("Team " + team.getTeamId() + " is " + team.getStatus()
                    + " (workload " + team.getCurrentWorkload() + "/" + team.getMaxIncidents()
                    + ") and cannot be assigned.");
        }
        if (!team.hasEquipment(incident.getRequiredEquipment())) {
            throw new MissingEquipmentException("Team " + team.getTeamId()
                    + " does not have the required equipment " + incident.getRequiredEquipment() + ".");
        }
        if (!team.canHandle(incident.getAnimal().getCategory()) || !team.hasSkill(incident.getRequiredSkill())) {
            throw new InvalidDataException("Team " + team.getTeamId() + " cannot handle this incident "
                    + "(needs " + incident.getAnimal().getCategory() + " and " + incident.getRequiredSkill() + ").");
        }

        incident.assignTeam(team, coordinator);
        team.addIncident();
        fileManager.saveAllIncidents(incidents);
        fileManager.saveAllTeams(teams);
        fileManager.writeLog("Team " + team.getTeamId() + " assigned to " + incident.getIncidentId()
                + " by " + coordinator.getName() + ".");
    }

    /**
     * Use case: Update Incident Status.
     * Allowed order: Assigned -> In Progress -> Completed. Only the assigned team can change it.
     */
    public synchronized void updateIncidentStatus(String incidentId, String teamId, IncidentStatus newStatus)
            throws RescueSystemException {
        RescueIncident incident = findIncident(incidentId);
        RescueTeam team = incident.getAssignedTeam();
        if (team == null || !team.getTeamId().equalsIgnoreCase(teamId.trim())) {
            throw new InvalidDataException("Team " + teamId + " is not assigned to incident "
                    + incident.getIncidentId() + ".");
        }

        IncidentStatus next = incident.getStatus().next();
        if (next == null || next != newStatus) {
            throw new InvalidDataException("Status cannot change from " + incident.getStatus()
                    + " to " + newStatus + ".");
        }

        incident.setStatus(next);
        if (next == IncidentStatus.COMPLETED) {
            team.removeIncident();     // the team is free for another incident
        }
        fileManager.saveAllIncidents(incidents);
        fileManager.saveAllTeams(teams);
        fileManager.writeLog("Incident " + incident.getIncidentId() + " is now " + next + ".");
    }

    // =========================================================== REPORT

    /** Use case: Generate Rescue Report. Lists completed and pending incidents and saves the report. */
    public synchronized String generateReport() throws FileOperationException {
        StringBuilder completed = new StringBuilder();
        StringBuilder pending = new StringBuilder();
        int completedCount = 0;
        int pendingCount = 0;

        for (RescueIncident incident : getIncidentsByPriority()) {
            if (incident.getStatus() == IncidentStatus.COMPLETED) {
                completed.append("  ").append(incident).append("\n");
                completedCount++;
            } else {
                pending.append("  ").append(incident).append("\n");
                pendingCount++;
            }
        }

        String line = "------------------------------------------------------------\n";
        String report = "URBAN WILDLIFE RESCUE REPORT\n"
                + line
                + "COMPLETED INCIDENTS (" + completedCount + ")\n"
                + (completedCount == 0 ? "  None\n" : completed.toString())
                + line
                + "PENDING INCIDENTS (" + pendingCount + ")\n"
                + (pendingCount == 0 ? "  None\n" : pending.toString())
                + line
                + "Total incidents: " + (completedCount + pendingCount) + "\n";

        fileManager.writeReport(report);
        fileManager.writeLog("Rescue report generated.");
        return report;
    }
    // =========================================================== CONCURRENCY

    /**
     * Processes several incoming reports at the same time, one thread per report.
     * Returns the error messages of the reports that failed (empty list = all worked).
     */
    public ArrayList<String> processIncomingReports(ArrayList<RescueIncident> reports) {
        ArrayList<ReportProcessorTask> tasks = new ArrayList<>();
        ArrayList<Thread> threads = new ArrayList<>();

        for (RescueIncident report : reports) {
            ReportProcessorTask task = new ReportProcessorTask(this, report);
            Thread thread = new Thread(task, "Reporter-Thread-" + (threads.size() + 1));
            tasks.add(task);
            threads.add(thread);
            thread.start();               // all threads now run at the same time
        }
        waitForAll(threads);              // wait until every thread has finished

        ArrayList<String> errors = new ArrayList<>();
        for (ReportProcessorTask task : tasks) {
            if (task.getErrorMessage() != null) {
                errors.add(task.getErrorMessage());
            }
        }
        return errors;
    }

    /** Searches suitable teams for every pending incident at the same time, one thread per incident. */
    public synchronized ArrayList<TeamMatchingTask> matchPendingIncidents() {
        ArrayList<TeamMatchingTask> tasks = new ArrayList<>();
        ArrayList<Thread> threads = new ArrayList<>();

        for (RescueIncident incident : getIncidentsByPriority()) {
            if (incident.getStatus() == IncidentStatus.PENDING_ASSIGNMENT) {
                TeamMatchingTask task = new TeamMatchingTask(teamMatcher, incident, new ArrayList<>(teams));
                Thread thread = new Thread(task, "Matcher-Thread-" + (threads.size() + 1));
                tasks.add(task);
                threads.add(thread);
                thread.start();
            }
        }
        waitForAll(threads);
        return tasks;
    }

    /** join() makes the current thread wait until the other thread has finished. */
    private void waitForAll(ArrayList<Thread> threads) {
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Waiting for threads was interrupted.");
            }
        }
    }

    // =========================================================== HELPERS

    /** Critical = 0, High = 1, Medium = 2, Low = 3 (the enum order). Not assessed yet = last. */
    private int levelRank(PriorityLevel level) {
        if (level == null) {
            return PriorityLevel.values().length;
        }
        return level.ordinal();
    }

    /** If the ID is INC-0007, the next new ID must be at least INC-0008. */
    private void updateNextIdNumber(String incidentId) {
        try {
            int number = Integer.parseInt(incidentId.substring(4));
            if (number >= nextIdNumber) {
                nextIdNumber = number + 1;
            }
        } catch (NumberFormatException | StringIndexOutOfBoundsException e) {
            // an ID in another format does not change the counter
        }
    }
}