import exception.InvalidDataException;
import exception.TeamUnavailableException;
import model.Animal;
import model.AnimalCondition;
import model.AnimalType;
import model.Bird;
import model.Equipment;
import model.IncidentStatus;
import model.PriorityLevel;
import model.Mammal;
import model.Reporter;
import model.RescueIncident;
import model.RescueTeam;
import model.RiskLevel;
import model.TeamStatus;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ModelTest {

    private RescueTeam makeTeam(TeamStatus status, int max) throws InvalidDataException {
        ArrayList<Equipment> equipment = new ArrayList<>();
        equipment.add(new Equipment("Animal Carrier"));
        return new RescueTeam("T001", new ArrayList<>(Arrays.asList("Nimal")),
                new ArrayList<>(Arrays.asList(AnimalType.BIRD)), new ArrayList<>(Arrays.asList("First Aid")),
                equipment, status, max);
    }

    // ---------- Animal (inheritance and polymorphism) ----------

    @Test
    public void createAnimalMakesTheRightSubclass() throws InvalidDataException {
        Animal bird = Animal.createAnimal("bird", "injured");
        Animal mammal = Animal.createAnimal("MAMMAL", "Trapped");
        assertTrue(bird instanceof Bird);
        assertTrue(mammal instanceof Mammal);
        assertEquals(AnimalType.BIRD, bird.getCategory());       // polymorphism: each subclass answers differently
        assertEquals(AnimalType.MAMMAL, mammal.getCategory());
        assertEquals(AnimalCondition.INJURED, bird.getCondition());
    }

    @Test(expected = InvalidDataException.class)
    public void invalidAnimalType() throws InvalidDataException {
        Animal.createAnimal("Fish", "Injured");
    }

    @Test(expected = InvalidDataException.class)
    public void invalidCondition() throws InvalidDataException {
        Animal.createAnimal("Bird", "Hungry");
    }

    // ---------- RescueIncident ----------

    @Test(expected = InvalidDataException.class)
    public void missingLocation() throws InvalidDataException {
        new RescueIncident("INC-0001", new Bird(AnimalCondition.INJURED), "  ", RiskLevel.LOW, 1, false, null,
                new Reporter("A", "1", false));
    }

    @Test
    public void newIncidentIsPendingAndSkillDependsOnCondition() throws InvalidDataException {
        RescueIncident incident = new RescueIncident("inc-0001", new Bird(AnimalCondition.TRAPPED), "Roof",
                RiskLevel.HIGH, 1, false, null, new Reporter("A", "1", false));
        assertEquals("INC-0001", incident.getIncidentId());
        assertEquals(IncidentStatus.PENDING_ASSIGNMENT, incident.getStatus());
        assertEquals("Extraction", incident.getRequiredSkill());
    }

    // ---------- RescueTeam ----------

    @Test
    public void teamWorkloadAndStatus() throws Exception {
        RescueTeam team = makeTeam(TeamStatus.AVAILABLE, 2);
        team.addIncident();
        assertEquals(TeamStatus.ASSIGNED, team.getStatus());
        assertTrue(team.hasCapacity());                 // 1 of 2, so it can take one more
        team.addIncident();
        assertFalse(team.hasCapacity());                // 2 of 2, full
        team.removeIncident();
        team.removeIncident();
        assertEquals(TeamStatus.AVAILABLE, team.getStatus());
        assertEquals(0, team.getCurrentWorkload());
    }

    @Test(expected = TeamUnavailableException.class)
    public void fullTeamCannotTakeMore() throws Exception {
        RescueTeam team = makeTeam(TeamStatus.AVAILABLE, 1);
        team.addIncident();
        team.addIncident();
    }

    @Test(expected = InvalidDataException.class)
    public void teamWithNoAnimalTypes() throws InvalidDataException {
        new RescueTeam("T009", new ArrayList<>(Arrays.asList("Ann")), new ArrayList<>(),
                new ArrayList<>(), null, TeamStatus.AVAILABLE, 1);
    }

    // ---------- enums ----------

    @Test
    public void enumsReadTextIgnoringCase() throws InvalidDataException {
        assertEquals(AnimalType.REPTILE, AnimalType.fromText("reptile"));
        assertEquals(RiskLevel.MEDIUM, RiskLevel.fromText("MEDIUM"));
        assertEquals(IncidentStatus.IN_PROGRESS, IncidentStatus.fromText("In Progress"));
        assertEquals("In Progress", IncidentStatus.IN_PROGRESS.toString());   // label used in files and output
    }

    @Test(expected = InvalidDataException.class)
    public void invalidEnumTextIsRejected() throws InvalidDataException {
        AnimalType.fromText("Fish");
    }

    @Test
    public void conditionStoresPointsAndSkill() {
        assertEquals(4, AnimalCondition.INJURED.getPriorityPoints());
        assertEquals("Extraction", AnimalCondition.TRAPPED.getRequiredSkill());
        assertEquals(3, RiskLevel.HIGH.getPriorityPoints());
    }

    @Test
    public void statusMovesForwardOnly() {
        assertEquals(IncidentStatus.IN_PROGRESS, IncidentStatus.ASSIGNED.next());
        assertEquals(IncidentStatus.COMPLETED, IncidentStatus.IN_PROGRESS.next());
        assertEquals(null, IncidentStatus.PENDING_ASSIGNMENT.next());
        assertEquals(null, IncidentStatus.COMPLETED.next());
    }

    @Test
    public void priorityLevelFromScore() throws InvalidDataException {
        assertEquals(PriorityLevel.CRITICAL, PriorityLevel.fromScore(12));
        assertEquals(PriorityLevel.LOW, PriorityLevel.fromScore(0));
    }

    @Test
    public void csvLineHasAllFields() throws InvalidDataException {
        assertEquals(8, makeTeam(TeamStatus.AVAILABLE, 2).toCsv().split(",", -1).length);
        RescueIncident incident = new RescueIncident("INC-0001", new Bird(AnimalCondition.INJURED), "Park", RiskLevel.LOW, 1, false,
                null, new Reporter("A", "1", false));
        assertEquals(17, incident.toCsv().split(",", -1).length);
    }
}