package model;

import exception.InvalidDataException;

/**
 * A piece of rescue equipment, for example "Animal Carrier".
 */
public class Equipment {

    private String name;

    public Equipment(String name) throws InvalidDataException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidDataException("Equipment name must not be empty.");
        }
        this.name = name.trim();
    }

    public String getName() {
        return name;
    }

    /** Two pieces of equipment are the same if their names match (ignoring capital letters). */
    public boolean sameAs(Equipment other) {
        return name.equalsIgnoreCase(other.getName());
    }

    @Override
    public String toString() {
        return name;
    }
}
