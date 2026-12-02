package model;

import exception.InvalidDataException;

public class Mammal extends Animal {

    public  Mammal(String condition) throws InvalidDataException {
        super(condition);
    }

    @Override
    public String getCategory() {
        return "Mammal";
    }
}