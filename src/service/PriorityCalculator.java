package service;

import exception.InvalidDataException;
import model.PriorityLevel;
import model.RescueIncident;

/**
 * Calculates how urgent an incident is.
 *
 * Score = condition points + danger points + animal count points + location risk points
 * The condition points and risk points are stored in the AnimalCondition and RiskLevel enums.
 *   Immediate danger:   Yes 4, No 0
 *   Number of animals:  1 animal = 1, 2 to 3 animals = 2, 4 or more = 3
 * The score is turned into a level by PriorityLevel.fromScore().
 */
public class PriorityCalculator {

    public int calculateScore(RescueIncident incident) throws InvalidDataException {
        if (incident == null) {
            throw new InvalidDataException("Invalid priority information: no incident given.");
        }
        int score = 0;

        // 1. animal condition (points come from the enum)
        score += incident.getAnimal().getCondition().getPriorityPoints();

        // 2. immediate danger
        if (incident.isImmediateDanger()) {
            score += 4;
        }

        // 3. number of animals
        int count = incident.getNumberOfAnimals();
        if (count == 1) {
            score += 1;
        } else if (count <= 3) {
            score += 2;
        } else {
            score += 3;
        }

        // 4. location / environmental risk (points come from the enum)
        score += incident.getLocationRisk().getPriorityPoints();
        return score;
    }

    public PriorityLevel classify(int score) throws InvalidDataException {
        return PriorityLevel.fromScore(score);
    }
}