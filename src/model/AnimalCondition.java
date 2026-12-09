package model;

import exception.InvalidDataException;

/**
 * The condition of an animal. Each condition also stores its priority points
 * and the rescue skill a team needs, so these rules are kept in one place.
 */
public enum AnimalCondition {
    INJURED("Injured", 4, "First Aid"),
    TRAPPED("Trapped", 3, "Extraction"),
    DISPLACED("Displaced", 2, "Relocation"),
    ABANDONED("Abandoned", 2, "Care");

    private final String label;
    private final int priorityPoints;
    private final String requiredSkill;

    AnimalCondition(String label, int priorityPoints, String requiredSkill) {
        this.label = label;
        this.priorityPoints = priorityPoints;
        this.requiredSkill = requiredSkill;
    }

    public int getPriorityPoints() {
        return priorityPoints;
    }

    public String getRequiredSkill() {
        return requiredSkill;
    }

    public static AnimalCondition fromText(String text) throws InvalidDataException {
        if (text != null) {
            for (AnimalCondition condition : values()) {
                if (condition.label.equalsIgnoreCase(text.trim()) || condition.name().equalsIgnoreCase(text.trim())) {
                    return condition;
                }
            }
        }
        throw new InvalidDataException("Invalid animal condition: " + text
                + ". Use Injured, Trapped, Displaced or Abandoned.");
    }

    @Override
    public String toString() {
        return label;
    }
}
