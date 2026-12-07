package app.model;

/**
 * Animal species, with reference values (average weight, life span, senior age)
 * used to monitor the animals of that species.
 */
public class Species {

    public int id;

    public String name;

    public String description;

    public double averageWeight;

    public int averageLifeSpan;

    public int seniorAge;

    /**
     * Default constructor
     */
    public Species() {
    }
}
