package model;

import exception.InvalidDataException;

/**
 * An animal that is involved in an incident.
 * This class is abstract because every animal must be a Bird, Reptile or Mammal.
 */
public abstract class Animal {

    private AnimalCondition condition;

    public Animal(AnimalCondition condition) throws InvalidDataException {
        setCondition(condition);
    }

    public AnimalCondition getCondition() {
        return condition;
    }

    public void setCondition(AnimalCondition condition) throws InvalidDataException {
        if (condition == null) {
            throw new InvalidDataException("Animal condition is missing.");
        }
        this.condition = condition;
    }

    /** Each subclass returns its own type: BIRD, REPTILE or MAMMAL. */
    public abstract AnimalType getCategory();

    /** Creates the correct subclass for the given type. */
    public static Animal createAnimal(AnimalType type, AnimalCondition condition) throws InvalidDataException {
        if (type == null) {
            throw new InvalidDataException("Animal type is missing.");
        }
        switch (type) {
            case BIRD:
                return new Bird(condition);
            case REPTILE:
                return new Reptile(condition);
            default:
                return new Mammal(condition);
        }
    }

    /** Same as above, but from text (used when reading the CSV file). */
    public static Animal createAnimal(String type, String condition) throws InvalidDataException {
        return createAnimal(AnimalType.fromText(type), AnimalCondition.fromText(condition));
    }

    @Override
    public String toString() {
        return getCategory() + " (" + condition + ")";
    }
}
