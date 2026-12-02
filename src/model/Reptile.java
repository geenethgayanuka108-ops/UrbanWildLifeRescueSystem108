package model;

import exception.InvalidDataException;

public class Reptile extends Animal {

    public Reptile(String condition) throws InvalidDataException {
        super(condition);
    }

    @Override
    public String getCategory() {
        return "Reptile";
    }
}