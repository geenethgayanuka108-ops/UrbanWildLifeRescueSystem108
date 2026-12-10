package model;

import exception.InvalidDataException;

public class Mammal extends Animal {

    public Mammal(AnimalCondition condition) throws InvalidDataException {
        super(condition);
    }

    @Override
    public AnimalType getCategory() {
        return AnimalType.MAMMAL;
    }
}
