package app.model;

import java.util.Date;

public abstract class Animal {

    public int id;

    public String name;

    public Sex sex;

    public Date birthDate;

    public Date acquisitionDate;

    public Date deathDate;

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
