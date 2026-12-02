package model;

import exception.InvalidDataException;

/**
 * An animal that is involved in an incident.
 * This class is abstract because every animal must be a Bird, Reptile or Mammal.
 */
public abstract class Animal {

    public static final String[] CONDITIONS = {"Injured", "Trapped", "Displaced", "Abandoned"};

    private String condition;

    public Animal(String condition) throws InvalidDataException {
        setCondition(condition);
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) throws InvalidDataException {
        if (condition != null) {
            for (String allowed : CONDITIONS) {
                if (allowed.equalsIgnoreCase(condition.trim())) {
                    this.condition = allowed;
                    return;
                }
            }
        }
        throw new InvalidDataException("Invalid animal condition: " + condition
                + ". Use Injured, Trapped, Displaced or Abandoned.");
    }

    /** Each subclass returns its own category: Bird, Reptile or Mammal. */
    public abstract String getCategory();

    /** Creates the correct type of animal from the text the user typed. */
    public static Animal createAnimal(String type, String condition) throws InvalidDataException {
        if (type == null) {
            throw new InvalidDataException("Animal type is missing.");
        }
        switch (type.trim().toLowerCase()) {
            case "bird":
                return new Bird(condition);
            case "reptile":
                return new Reptile(condition);
            case "mammal":
                return new Mammal(condition);
            default:
                throw new InvalidDataException("Invalid animal type: " + type + ". Use Bird, Reptile or Mammal.");
        }
    }

    @Override
    public String toString() {
        return getCategory() + " (" + condition + ")";
    }
}