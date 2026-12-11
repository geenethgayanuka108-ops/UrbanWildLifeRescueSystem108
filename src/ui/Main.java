package ui;

import exception.InvalidDataException;
import exception.RescueSystemException;
import file.FileManager;
import model.Animal;
import model.AnimalCondition;
import model.AnimalType;
import model.Equipment;
import model.IncidentStatus;
import model.Reporter;
import model.RescueCoordinator;
import model.RescueIncident;
import model.RescueTeam;
import model.RiskLevel;
import model.TeamStatus;
import service.IncidentManager;
import service.TeamMatchingTask;

import java.util.ArrayList;
import java.util.Scanner;

/**
 * The console menu of the system. It reads and checks the user's input,
 * calls IncidentManager, and shows the results.
 * Every error is caught here, so wrong input never stops the program.
 */
public class Main {

    private IncidentManager manager;
    private Scanner scanner;
    private RescueCoordinator coordinator;

    public Main (IncidentManager manager, Scanner scanner) {
        this.manager = manager;
        this.scanner = scanner;
    }

    public static void main(String[] args) {
        FileManager fileManager = new FileManager("data/teams.csv", "data/incidents.csv",
                "data/rescue_report.txt", "data/log.txt");
        IncidentManager manager = new IncidentManager(fileManager);
        try {
            manager.loadData();
            System.out.println("Loaded " + manager.getTeams().size() + " teams and "
                    + manager.getIncidentsByPriority().size() + " incidents.");
        } catch (RescueSystemException e) {
            System.out.println("Error while loading data: " + e.getMessage());
            System.out.println("Please fix the CSV file and start the program again.");
            return;
        }
        Main ui = new Main(manager, new Scanner(System.in));
        ui.start();
    }

    public void start() {
        System.out.println("=============================================");
        System.out.println("  Urban Wildlife Rescue Coordination System");
        System.out.println("=============================================");
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("------------- MAIN MENU -------------");
            System.out.println(" 1. Reporter");
            System.out.println(" 2. Rescue coordinator");
            System.out.println(" 3. Rescue team");
            System.out.println(" 0. Exit");
            String choice = readLine("Who are you? Choose an option (0-3): ");
            switch (choice) {
                case "1": reporterMenu(); break;
                case "2": coordinatorMenu(); break;
                case "3": rescueTeamMenu(); break;
                case "0": running = false; break;
                default: System.out.println("Invalid option. Please enter a number from 0 to 3.");
            }
        }
        System.out.println("Goodbye!");
    }

    // =========================================================== ROLE MENUS

    private void reporterMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("----------- REPORTER MENU -----------");
            System.out.println(" 1. Report an incident");
            System.out.println(" 0. Back to main menu");
            String choice = readLine("Choose an option (0-1): ");
            switch (choice) {
                case "1": reportIncident(); break;
                case "0": back = true; break;
                default: System.out.println("Invalid option. Please enter 0 or 1.");
            }
        }
    }

    private void coordinatorMenu() {
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("------- RESCUE COORDINATOR MENU -------");
            System.out.println(" 1. View incidents");
            System.out.println(" 2. Register a rescue team");
            System.out.println(" 3. Search available teams for an incident");
            System.out.println(" 4. Assign a rescue team");
            System.out.println(" 5. Generate rescue report");
            System.out.println(" 6. Process several incoming reports at once (threads)");
            System.out.println(" 7. Match teams for all pending incidents (threads)");
            System.out.println(" 0. Back to main menu");
            String choice = readLine("Choose an option (0-7): ");
            switch (choice) {
                case "1": viewIncidents(); break;
                case "2": registerTeam(); break;
                case "3": searchTeams(); break;
                case "4": assignTeam(); break;
                case "5": generateReport(); break;
                case "6": processReportsConcurrently(); break;
                case "7": matchTeamsConcurrently(); break;
                case "0": back = true; break;
                default: System.out.println("Invalid option. Please enter a number from 0 to 7.");
            }
        }
    }

    /** The team enters its ID once, then every option works on that team. */
    private void rescueTeamMenu() {
        String teamId = readText("Enter your team ID (e.g. T001): ");
        RescueTeam team;
        try {
            team = manager.findTeam(teamId);
        } catch (InvalidDataException e) {
            System.out.println("Error: " + e.getMessage());
            return;
        }
        boolean back = false;
        while (!back) {
            System.out.println();
            System.out.println("------- RESCUE TEAM MENU (" + team.getTeamId() + ") -------");
            System.out.println(" 1. View my incidents");
            System.out.println(" 2. Update incident status");
            System.out.println(" 0. Back to main menu");
            String choice = readLine("Choose an option (0-2): ");
            switch (choice) {
                case "1": viewTeamIncidents(team); break;
                case "2": updateStatus(team); break;
                case "0": back = true; break;
                default: System.out.println("Invalid option. Please enter a number from 0 to 2.");
            }
        }
    }

    // =========================================================== MENU OPTIONS

    private void reportIncident() {
        System.out.println("\n--- Report an incident ---");
        try {
            AnimalType type = readAnimalType();
            AnimalCondition condition = readCondition();
            Animal animal = Animal.createAnimal(type, condition);
            String location = readText("Approximate location: ");
            RiskLevel risk = readRiskLevel();
            int count = readPositiveNumber("Number of animals: ");
            boolean danger = readYesNo("Immediate danger? (Yes/No): ");
            ArrayList<Equipment> equipment = readEquipment(
                    "Special equipment needed, separated by commas (press Enter if none): ");
            String reporterName = readText("Your name: ");
            String contact = readText("Your contact number or email: ");
            boolean staff = readYesNo("Are you an organisation staff member? (Yes/No): ");
            Reporter reporter = new Reporter(reporterName, contact, staff);

            RescueIncident incident = manager.reportIncident(animal, location, risk, count, danger, equipment, reporter);
            System.out.println("Incident reported successfully!");
            System.out.println("  Incident ID : " + incident.getIncidentId());
            System.out.println("  Priority    : " + incident.getPriorityLevel() + " (score " + incident.getPriorityScore() + ")");
            System.out.println("  Status      : " + incident.getStatus());
        } catch (RescueSystemException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewIncidents() {
        System.out.println("\n--- All incidents (Critical first) ---");
        ArrayList<RescueIncident> list = manager.getIncidentsByPriority();
        if (list.isEmpty()) {
            System.out.println("No incidents have been reported yet.");
            return;
        }
        for (RescueIncident incident : list) {
            System.out.println("  " + incident);
        }
        // count the incidents in each status (values() gives every status of the enum)
        String summary = "Summary:";
        for (IncidentStatus status : IncidentStatus.values()) {
            int count = 0;
            for (RescueIncident incident : list) {
                if (incident.getStatus() == status) {
                    count++;
                }
            }
            summary += "  " + status + " " + count;
        }
        System.out.println(summary);
        String id = readLine("Enter an incident ID for full details (or press Enter to go back): ");
        if (id.isEmpty()) {
            return;
        }
        try {
            RescueIncident incident = manager.findIncident(id);
            System.out.println(incident);
            System.out.println("  Location risk    : " + incident.getLocationRisk());
            System.out.println("  Immediate danger : " + (incident.isImmediateDanger() ? "Yes" : "No"));
            System.out.println("  Required skill   : " + incident.getRequiredSkill());
            System.out.println("  Equipment needed : " + incident.getRequiredEquipment());
            System.out.println("  Reported by      : " + incident.getReporter());
            if (incident.getAssignedBy() != null) {
                System.out.println("  Assigned by      : " + incident.getAssignedBy());
            }
        } catch (InvalidDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void registerTeam() {
        System.out.println("\n--- Register a rescue team ---");
        try {
            String teamId = readText("Team ID (e.g. T005): ");
            ArrayList<String> members = readList("Team members, separated by commas: ");
            ArrayList<AnimalType> types = readAnimalTypes();
            ArrayList<String> skills = readList("Rescue skills (First Aid, Extraction, Relocation, Care), separated by commas: ");
            ArrayList<Equipment> equipment = readEquipment("Equipment, separated by commas (press Enter if none): ");
            TeamStatus status = readNewTeamStatus();
            int max = readPositiveNumber("Maximum number of incidents at the same time: ");

            RescueTeam team = new RescueTeam(teamId, members, types, skills, equipment, status, max);
            manager.registerTeam(team);
            System.out.println("Team " + team.getTeamId() + " registered successfully!");
        } catch (RescueSystemException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void searchTeams() {
        System.out.println("\n--- Search available teams ---");
        String id = readText("Incident ID: ");
        showSuitableTeams(id);
    }

    private void assignTeam() {
        System.out.println("\n--- Assign a rescue team ---");
        String id = readText("Incident ID: ");
        ArrayList<RescueTeam> suitable = showSuitableTeams(id);
        if (suitable == null || suitable.isEmpty()) {
            return;
        }
        String teamId = readText("Enter the team ID to assign: ");
        try {
            manager.assignTeam(id, teamId, getCoordinator());
            System.out.println("Team " + teamId.toUpperCase() + " assigned to " + id.toUpperCase() + " successfully!");
        } catch (RescueSystemException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Lists the incidents that are assigned to this team and not completed yet. */
    private void viewTeamIncidents(RescueTeam team) {
        System.out.println("\n--- Incidents assigned to " + team.getTeamId() + " ---");
        int count = 0;
        for (RescueIncident incident : manager.getIncidentsByPriority()) {
            if (incident.getAssignedTeam() == team && incident.getStatus() != IncidentStatus.COMPLETED) {
                System.out.println("  " + incident);
                System.out.println("      Location: " + incident.getLocation()
                        + " | Skill needed: " + incident.getRequiredSkill()
                        + " | Reporter contact: " + incident.getReporter().getContactDetails());
                count++;
            }
        }
        if (count == 0) {
            System.out.println("Your team has no open incidents.");
        }
    }

    private void updateStatus(RescueTeam team) {
        System.out.println("\n--- Update incident status ---");
        String id = readText("Incident ID: ");
        try {
            RescueIncident incident = manager.findIncident(id);
            if (incident.getAssignedTeam() != team) {
                System.out.println("Error: Incident " + incident.getIncidentId() + " is not assigned to team "
                        + team.getTeamId() + ".");
                return;
            }
            IncidentStatus next = incident.getStatus().next();
            if (next == null) {
                System.out.println("The status of " + incident.getIncidentId() + " is " + incident.getStatus()
                        + " and cannot be changed now.");
                return;
            }
            System.out.println("Current status: " + incident.getStatus() + ". Next status: " + next);
            if (readYesNo("Change the status to " + next + "? (Yes/No): ")) {
                manager.updateIncidentStatus(id, team.getTeamId(), next);
                System.out.println("Status updated to " + next + ".");
            }
        } catch (RescueSystemException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void generateReport() {
        try {
            System.out.println();
            System.out.println(manager.generateReport());
            System.out.println("The report was saved to data/rescue_report.txt");
        } catch (RescueSystemException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    /** Creates some sample reports and processes them in separate threads at the same time. */
    private void processReportsConcurrently() {
        System.out.println("\n--- Process several incoming reports at the same time ---");
        try {
            Reporter reporter = new Reporter("Hotline Operator", "0112345678", true);
            ArrayList<RescueIncident> reports = new ArrayList<>();
            reports.add(new RescueIncident(manager.generateIncidentId(), Animal.createAnimal(AnimalType.BIRD, AnimalCondition.TRAPPED),
                    "Rooftop near Galle Road", RiskLevel.HIGH, 1, true, readEquipmentList("Climbing Equipment"), reporter));
            reports.add(new RescueIncident(manager.generateIncidentId(), Animal.createAnimal(AnimalType.MAMMAL, AnimalCondition.INJURED),
                    "Viharamahadevi Park", RiskLevel.MEDIUM, 2, false, readEquipmentList("Animal Carrier"), reporter));
            reports.add(new RescueIncident(manager.generateIncidentId(), Animal.createAnimal(AnimalType.REPTILE, AnimalCondition.DISPLACED),
                    "Drain on Main Street", RiskLevel.LOW, 1, false, readEquipmentList("Catch Pole"), reporter));

            ArrayList<String> errors = manager.processIncomingReports(reports);
            System.out.println((reports.size() - errors.size()) + " of " + reports.size() + " reports processed.");
            for (String error : errors) {
                System.out.println("  Error: " + error);
            }
        } catch (InvalidDataException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void matchTeamsConcurrently() {
        System.out.println("\n--- Match teams for all pending incidents at the same time ---");
        ArrayList<TeamMatchingTask> results = manager.matchPendingIncidents();
        if (results.isEmpty()) {
            System.out.println("There are no pending incidents.");
        }
        for (TeamMatchingTask task : results) {
            ArrayList<String> ids = new ArrayList<>();
            for (RescueTeam team : task.getSuitableTeams()) {
                ids.add(team.getTeamId());
            }
            String teams = ids.isEmpty() ? "no suitable team (stays Pending Assignment)" : String.join(", ", ids);
            System.out.println("  " + task.getIncident().getIncidentId() + " -> " + teams);
        }
    }

    /** Prints the suitable teams for an incident. Returns null if the incident cannot be assigned. */
    private ArrayList<RescueTeam> showSuitableTeams(String incidentId) {
        try {
            RescueIncident incident = manager.findIncident(incidentId);
            System.out.println(incident);
            if (incident.getStatus() != IncidentStatus.PENDING_ASSIGNMENT) {
                System.out.println("This incident already has a team.");
                return null;
            }
            ArrayList<RescueTeam> teams = manager.searchAvailableTeams(incidentId);
            if (teams.isEmpty()) {
                System.out.println("No suitable team is available. The incident stays Pending Assignment.");
            } else {
                System.out.println("Suitable teams (lowest workload first):");
                for (RescueTeam team : teams) {
                    System.out.println("  " + team);
                }
            }
            return teams;
        } catch (InvalidDataException e) {
            System.out.println("Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * The coordinator's details are only needed when a team is assigned, because the
     * incident records who assigned it. They are asked the first time and then remembered.
     */
    private RescueCoordinator getCoordinator() throws InvalidDataException {
        if (coordinator == null) {
            System.out.println("Please enter your coordinator details (asked only once).");
            String staffId = readText("Your staff ID: ");
            String name = readText("Your name: ");
            coordinator = new RescueCoordinator(staffId, name);
        }
        return coordinator;
    }

    // =========================================================== INPUT VALIDATION

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {      // no more input (for example the input was closed)
            System.out.println("\nNo more input. Goodbye!");
            System.exit(0);
        }
        return scanner.nextLine().trim();
    }

    /** Asks again until the user types something. Commas are not allowed because the files are CSV. */
    private String readText(String prompt) {
        while (true) {
            String input = readLine(prompt);
            if (input.isEmpty()) {
                System.out.println("  This field cannot be empty.");
            } else if (input.contains(",")) {
                System.out.println("  Please do not use commas.");
            } else {
                return input;
            }
        }
    }

    /** Asks again until the user types one of the allowed options. */
    private String readOption(String prompt, String[] options) {
        while (true) {
            String input = readLine(prompt);
            for (String option : options) {
                if (option.equalsIgnoreCase(input)) {
                    return option;
                }
            }
            System.out.println("  Invalid choice. Please type one of: " + String.join(", ", options));
        }
    }

    // Each reader below asks again until the text matches a value of the enum.
    // fromText() throws InvalidDataException for wrong input, and its message is shown.

    private AnimalType readAnimalType() {
        while (true) {
            try {
                return AnimalType.fromText(readLine("Animal type (Bird/Reptile/Mammal): "));
            } catch (InvalidDataException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private AnimalCondition readCondition() {
        while (true) {
            try {
                return AnimalCondition.fromText(readLine("Condition (Injured/Trapped/Displaced/Abandoned): "));
            } catch (InvalidDataException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private RiskLevel readRiskLevel() {
        while (true) {
            try {
                return RiskLevel.fromText(readLine("Location risk (Low/Medium/High): "));
            } catch (InvalidDataException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    /** Reads a list such as "Bird, Mammal". Asks again if any type is wrong, e.g. "Fish". */
    private ArrayList<AnimalType> readAnimalTypes() {
        while (true) {
            try {
                ArrayList<AnimalType> types = new ArrayList<>();
                for (String text : readList("Animal types (Bird, Reptile, Mammal), separated by commas: ")) {
                    AnimalType type = AnimalType.fromText(text);
                    if (!types.contains(type)) {
                        types.add(type);
                    }
                }
                return types;
            } catch (InvalidDataException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    /** A new team can only start as Available or Unavailable (Assigned is set by the system). */
    private TeamStatus readNewTeamStatus() {
        while (true) {
            try {
                TeamStatus status = TeamStatus.fromText(readLine("Status (Available/Unavailable): "));
                if (status != TeamStatus.ASSIGNED) {
                    return status;
                }
                System.out.println("  A new team must be Available or Unavailable.");
            } catch (InvalidDataException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private int readPositiveNumber(String prompt) {
        while (true) {
            String input = readLine(prompt);
            try {
                int number = Integer.parseInt(input);
                if (number > 0) {
                    return number;
                }
                System.out.println("  The number must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a whole number.");
            }
        }
    }

    private boolean readYesNo(String prompt) {
        String answer = readOption(prompt, new String[]{"Yes", "No", "Y", "N"});
        return answer.equals("Yes") || answer.equals("Y");
    }

    /** Reads a list typed with commas, e.g. "Nimal, Kasun". At least one item is needed. */
    private ArrayList<String> readList(String prompt) {
        while (true) {
            ArrayList<String> items = splitByComma(readLine(prompt));
            if (!items.isEmpty()) {
                return items;
            }
            System.out.println("  Please enter at least one value.");
        }
    }

    private ArrayList<Equipment> readEquipment(String prompt) throws InvalidDataException {
        return readEquipmentList(readLine(prompt));
    }

    private ArrayList<Equipment> readEquipmentList(String text) throws InvalidDataException {
        ArrayList<Equipment> equipment = new ArrayList<>();
        for (String name : splitByComma(text)) {
            equipment.add(new Equipment(name));
        }
        return equipment;
    }

    private ArrayList<String> splitByComma(String text) {
        ArrayList<String> items = new ArrayList<>();
        for (String part : text.split(",")) {
            if (!part.trim().isEmpty()) {
                items.add(part.trim());
            }
        }
        return items;
    }
}