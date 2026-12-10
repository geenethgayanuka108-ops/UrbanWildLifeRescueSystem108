package model;

import exception.InvalidDataException;

public class Reptile extends Animal {

    public Reptile(AnimalCondition condition) throws InvalidDataException {
        super(condition);
    }

    @Override
    public AnimalType getCategory() {
        return AnimalType.REPTILE;
    }
}
