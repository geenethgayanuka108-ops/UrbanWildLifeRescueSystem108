import exception.InvalidDataException;
import model.Animal;
import model.PriorityLevel;
import model.Reporter;
import model.RescueIncident;
import model.RiskLevel;
import org.junit.Test;
import service.PriorityCalculator;

import static org.junit.Assert.assertEquals;

public class PriorityCalculatorTest {

    private PriorityCalculator calculator = new PriorityCalculator();

    private RescueIncident makeIncident(String condition, boolean danger, int count, String risk)
            throws InvalidDataException {
        Reporter reporter = new Reporter("Test", "0770000000", false);
        return new RescueIncident("INC-0001", Animal.createAnimal("Bird", condition), "Park", RiskLevel.fromText(risk),
                count, danger, null, reporter);
    }

    @Test
    public void injuredInDangerWithManyAnimalsIsCritical() throws InvalidDataException {
        RescueIncident incident = makeIncident("Injured", true, 5, "High");
        int score = calculator.calculateScore(incident);
        assertEquals(14, score);                       // 4 + 4 + 3 + 3
        assertEquals(PriorityLevel.CRITICAL, calculator.classify(score));
    }

    @Test
    public void displacedWithNoDangerIsLow() throws InvalidDataException {
        RescueIncident incident = makeIncident("Displaced", false, 1, "Low");
        int score = calculator.calculateScore(incident);
        assertEquals(4, score);                        // 2 + 0 + 1 + 1
        assertEquals(PriorityLevel.LOW, calculator.classify(score));
    }

    @Test
    public void levelBoundaries() throws InvalidDataException {
        assertEquals(PriorityLevel.CRITICAL, calculator.classify(11));
        assertEquals(PriorityLevel.HIGH, calculator.classify(10));
        assertEquals(PriorityLevel.HIGH, calculator.classify(8));
        assertEquals(PriorityLevel.MEDIUM, calculator.classify(7));
        assertEquals(PriorityLevel.MEDIUM, calculator.classify(6));
        assertEquals(PriorityLevel.LOW, calculator.classify(5));
    }

    @Test(expected = InvalidDataException.class)
    public void negativeScoreIsInvalidPriority() throws InvalidDataException {
        calculator.classify(-1);
    }
}