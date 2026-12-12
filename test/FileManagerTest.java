import exception.FileOperationException;
import exception.InvalidDataException;
import file.FileManager;
import model.Animal;
import model.AnimalType;
import model.Equipment;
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

import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

/** File integrity tests: what is saved must load back exactly the same. */
public class FileManagerTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();   // a new empty folder for every test

    private String teamFile;
    private String incidentFile;
    private FileManager fileManager;

    @Before
    public void setUp() {
        teamFile = folder.getRoot() + "/teams.csv";
        incidentFile = folder.getRoot() + "/incidents.csv";
        fileManager = new FileManager(teamFile, incidentFile,
                folder.getRoot() + "/report.txt", folder.getRoot() + "/log.txt");
    }

    private void writeFile(String path, String text) throws Exception {
        try (FileWriter writer = new FileWriter(path)) {
            writer.write(text);
        }
    }

    private RescueTeam makeTeam() throws InvalidDataException {
        ArrayList<Equipment> equipment = new ArrayList<>();
        equipment.add(new Equipment("Animal Carrier"));
        return new RescueTeam("T001", new ArrayList<>(Arrays.asList("Nimal", "Kasun")),
                new ArrayList<>(Arrays.asList(AnimalType.BIRD)), new ArrayList<>(Arrays.asList("First Aid")),
                equipment, TeamStatus.AVAILABLE, 2);
    }

    @Test
    public void missingFilesGiveEmptyLists() throws Exception {
        assertTrue(fileManager.loadTeams().isEmpty());
        assertTrue(fileManager.loadIncidents(new ArrayList<>()).isEmpty());
    }

    @Test
    public void teamsAndIncidentsLoadBackTheSame() throws Exception {
        ArrayList<RescueTeam> teams = new ArrayList<>();
        teams.add(makeTeam());
        fileManager.saveAllTeams(teams);
        ArrayList<RescueTeam> loadedTeams = fileManager.loadTeams();
        assertEquals(teams.get(0).toCsv(), loadedTeams.get(0).toCsv());

        ArrayList<Equipment> needed = new ArrayList<>();
        needed.add(new Equipment("Animal Carrier"));
        RescueIncident incident = new RescueIncident("INC-0001", Animal.createAnimal("Bird", "Injured"),
                "Lake Road", RiskLevel.HIGH, 2, true, needed, new Reporter("Kamal", "077", false));
        incident.setPriority(13, PriorityLevel.CRITICAL);
        incident.assignTeam(loadedTeams.get(0), new RescueCoordinator("C01", "Nadeesha"));
        fileManager.saveIncident(incident);

        ArrayList<RescueIncident> loaded = fileManager.loadIncidents(loadedTeams);
        assertEquals(1, loaded.size());
        assertEquals(incident.toCsv(), loaded.get(0).toCsv());
        assertSame(loadedTeams.get(0), loaded.get(0).getAssignedTeam());   // linked to the same team object
    }

    @Test(expected = InvalidDataException.class)
    public void wrongNumberOfValuesIsInvalidCsv() throws Exception {
        writeFile(teamFile, "header\nT001,Nimal,Bird\n");
        fileManager.loadTeams();
    }

    @Test(expected = InvalidDataException.class)
    public void textInNumberColumnIsInvalidCsv() throws Exception {
        writeFile(teamFile, "header\nT001,Nimal,Bird,First Aid,,Available,two,0\n");
        fileManager.loadTeams();
    }

    @Test(expected = InvalidDataException.class)
    public void duplicateIncidentIdInFile() throws Exception {
        String row = "INC-0001,Bird,Injured,Lake,Low,1,No,,Ann,077,No,7,Medium,Pending Assignment,,,\n";
        writeFile(incidentFile, "header\n" + row + row);
        fileManager.loadIncidents(new ArrayList<>());
    }

    @Test(expected = FileOperationException.class)
    public void readFailure() throws Exception {
        // a folder cannot be read like a file, so reading must fail
        new FileManager(folder.getRoot().getPath(), incidentFile, "r.txt", "l.txt").loadTeams();
    }

    @Test(expected = FileOperationException.class)
    public void writeFailure() throws Exception {
        new FileManager(teamFile, incidentFile, folder.getRoot().getPath(), "l.txt").writeReport("text");
    }

    @Test
    public void logFileGetsALine() throws Exception {
        fileManager.writeLog("Test message");
        assertTrue(new File(folder.getRoot() + "/log.txt").length() > 0);
    }
}