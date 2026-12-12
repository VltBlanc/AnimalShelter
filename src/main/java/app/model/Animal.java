package app.model;

import java.time.LocalDate;

/**
 * Animal hosted by the shelter. Base class of the animal hierarchy, holding the
 * identity, health and life-cycle dates common to all animals.
 */
public abstract class Animal {

    public int id;

    public String name;

    public Sex sex;

    public LocalDate birthDate;

    public LocalDate acquisitionDate;

    public LocalDate deathDate;

    public boolean isPregnant;

    public int age;

    public String[] disabilityList;

    public String[] illnessList;

    /**
     * Default constructor
     */
    public Animal() {
    }
}
