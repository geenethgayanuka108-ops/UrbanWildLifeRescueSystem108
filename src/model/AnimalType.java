package model;

import exception.InvalidDataException;

/**
 * The three types of animal the system handles.
 */
public enum AnimalType {
    BIRD("Bird"),
    REPTILE("Reptile"),
    MAMMAL("Mammal");

    private final String label;     // the text shown to the user and saved in the CSV file

    AnimalType(String label) {
        this.label = label;
    }

    /** Turns text such as "bird" or "Bird" into AnimalType.BIRD. */
    public static AnimalType fromText(String text) throws InvalidDataException {
        if (text != null) {
            for (AnimalType type : values()) {
                if (type.label.equalsIgnoreCase(text.trim()) || type.name().equalsIgnoreCase(text.trim())) {
                    return type;
                }
            }
        }
        throw new InvalidDataException("Invalid animal type: " + text + ". Use Bird, Reptile or Mammal.");
    }

    @Override
    public String toString() {
        return label;
    }
}
