package model;

import exception.InvalidDataException;

public class Bird extends Animal {

    public Bird(String condition) throws InvalidDataException {
        super(condition);
    }

    @Override
    public String getCategory() {
        return "Bird";
    }
}