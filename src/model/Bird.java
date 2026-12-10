package model;

import exception.InvalidDataException;

public class Bird extends Animal {

    public Bird(AnimalCondition condition) throws InvalidDataException {
        super(condition);
    }

    @Override
    public AnimalType getCategory() {
        return AnimalType.BIRD;
    }
}