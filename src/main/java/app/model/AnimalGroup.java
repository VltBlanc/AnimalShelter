package app.model;

import java.time.LocalDate;

/**
 * Group of animals managed as a single unit (for example a litter or a colony),
 * when tracking each individual separately is not practical.
 */
public class AnimalGroup extends Animal {

    public int numberOfAnimals;

    public String name;

    public String[] illnessList;

    public LocalDate acquisitionDate;

    /**
     * Default constructor
     */
    public AnimalGroup() {
    }
}
