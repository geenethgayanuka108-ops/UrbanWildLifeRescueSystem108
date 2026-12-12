import exception.InvalidDataException;
import exception.MissingEquipmentException;
import exception.TeamUnavailableException;
import file.FileManager;
import model.Animal;
import model.AnimalCondition;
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
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import service.IncidentManager;
import service.TeamMatchingTask;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class IncidentManagerTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private FileManager fileManager;
    private IncidentManager manager;
    private RescueCoordinator coordinator;
    private Reporter reporter;

    private RescueTeam makeTeam(String id, String equipmentName, TeamStatus status) throws InvalidDataException {
        ArrayList<Equipment> equipment = new ArrayList<>();
        if (equipmentName != null) {
            equipment.add(new Equipment(equipmentName));
        }
        return new RescueTeam(id, new ArrayList<>(Arrays.asList("Member")), new ArrayList<>(Arrays.asList(AnimalType.BIRD)),
                new ArrayList<>(Arrays.asList("First Aid")), equipment, status, 2);
    }

    @Before
    public void setUp() throws Exception {
        fileManager = new FileManager(folder.getRoot() + "/teams.csv", folder.getRoot() + "/incidents.csv",
                folder.getRoot() + "/report.txt", folder.getRoot() + "/log.txt");
        manager = new IncidentManager(fileManager);
        coordinator = new RescueCoordinator("C01", "Nadeesha");
        reporter = new Reporter("Kamal", "077", false);
        manager.registerTeam(makeTeam("T001", "Animal Carrier", TeamStatus.AVAILABLE));
        manager.registerTeam(makeTeam("T002", null, TeamStatus.AVAILABLE));                 // no equipment
        manager.registerTeam(makeTeam("T003", "Animal Carrier", TeamStatus.UNAVAILABLE));
    }

    private RescueIncident reportInjuredBird() throws Exception {
        ArrayList<Equipment> needed = new ArrayList<>();
        needed.add(new Equipment("Animal Carrier"));
        return manager.reportIncident(Animal.createAnimal(AnimalType.BIRD, AnimalCondition.INJURED), "Lake Road", RiskLevel.HIGH, 1, true,
                needed, reporter);
    }

    @Test
    public void reportGivesUniqueIdAndPriority() throws Exception {
        RescueIncident first = reportInjuredBird();
        RescueIncident second = reportInjuredBird();
        assertEquals("INC-0001", first.getIncidentId());
        assertEquals("INC-0002", second.getIncidentId());
        assertEquals(PriorityLevel.CRITICAL, first.getPriorityLevel());
    }

    @Test(expected = InvalidDataException.class)
    public void duplicateIncidentId() throws Exception {
        RescueIncident incident = reportInjuredBird();
        manager.addIncident(incident);           // the same ID again
    }

    @Test(expected = InvalidDataException.class)
    public void duplicateTeamId() throws Exception {
        manager.registerTeam(makeTeam("T001", null, TeamStatus.AVAILABLE));
    }

    @Test
    public void onlySuitableTeamsAreFound() throws Exception {
        ArrayList<RescueTeam> teams = manager.searchAvailableTeams(reportInjuredBird().getIncidentId());
        assertEquals(1, teams.size());
        assertEquals("T001", teams.get(0).getTeamId());
    }

    @Test(expected = TeamUnavailableException.class)
    public void assignUnavailableTeam() throws Exception {
        manager.assignTeam(reportInjuredBird().getIncidentId(), "T003", coordinator);
    }

    @Test(expected = MissingEquipmentException.class)
    public void assignTeamWithoutEquipment() throws Exception {
        manager.assignTeam(reportInjuredBird().getIncidentId(), "T002", coordinator);
    }

    @Test
    public void fullLifeCycleIsSavedToFiles() throws Exception {
        String id = reportInjuredBird().getIncidentId();
        manager.assignTeam(id, "T001", coordinator);
        manager.updateIncidentStatus(id, "T001", IncidentStatus.IN_PROGRESS);
        manager.updateIncidentStatus(id, "T001", IncidentStatus.COMPLETED);
        assertEquals(0, manager.findTeam("T001").getCurrentWorkload());

        // a new manager reads the same files and must see the same data
        IncidentManager reloaded = new IncidentManager(fileManager);
        reloaded.loadData();
        assertEquals(IncidentStatus.COMPLETED, reloaded.findIncident(id).getStatus());
        assertEquals("T001", reloaded.findIncident(id).getAssignedTeam().getTeamId());
        assertEquals("INC-0002", reloaded.generateIncidentId());
    }

    @Test(expected = InvalidDataException.class)
    public void statusCannotSkipInProgress() throws Exception {
        String id = reportInjuredBird().getIncidentId();
        manager.assignTeam(id, "T001", coordinator);
        manager.updateIncidentStatus(id, "T001", IncidentStatus.COMPLETED);
    }

    @Test
    public void reportListsCompletedAndPending() throws Exception {
        String id = reportInjuredBird().getIncidentId();
        reportInjuredBird();
        manager.assignTeam(id, "T001", coordinator);
        manager.updateIncidentStatus(id, "T001", IncidentStatus.IN_PROGRESS);
        manager.updateIncidentStatus(id, "T001", IncidentStatus.COMPLETED);
        String report = manager.generateReport();
        assertTrue(report.contains("COMPLETED INCIDENTS (1)"));
        assertTrue(report.contains("PENDING INCIDENTS (1)"));
    }

    // ---------- concurrency tests ----------

    @Test
    public void manyReportsAtTheSameTimeAreAllSaved() throws Exception {
        ArrayList<RescueIncident> reports = new ArrayList<>();
        for (int i = 0; i < 30; i++) {
            reports.add(new RescueIncident(manager.generateIncidentId(), Animal.createAnimal("Mammal", "Trapped"),
                    "Street " + i, RiskLevel.MEDIUM, 1, i % 2 == 0, null, reporter));
        }
        ArrayList<String> errors = manager.processIncomingReports(reports);
        assertTrue(errors.isEmpty());
        assertEquals(30, manager.getIncidentsByPriority().size());

        // file integrity: all 30 incidents are in the file, each ID only once
        IncidentManager reloaded = new IncidentManager(fileManager);
        reloaded.loadData();
        HashSet<String> ids = new HashSet<>();
        for (RescueIncident incident : reloaded.getIncidentsByPriority()) {
            ids.add(incident.getIncidentId());
        }
        assertEquals(30, ids.size());
    }

    @Test
    public void concurrentMatchingGivesSameResultAsNormalSearch() throws Exception {
        for (int i = 0; i < 5; i++) {
            reportInjuredBird();
        }
        ArrayList<TeamMatchingTask> results = manager.matchPendingIncidents();
        assertEquals(5, results.size());
        for (TeamMatchingTask task : results) {
            String id = task.getIncident().getIncidentId();
            assertEquals(manager.searchAvailableTeams(id), task.getSuitableTeams());
        }
    }
}