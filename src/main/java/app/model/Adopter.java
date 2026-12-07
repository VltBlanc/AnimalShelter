package app.model;

/**
 * Person or household that adopts, or applies to adopt, an animal from the shelter.
 * {@code trusted} marks adopters already known and approved by the shelter.
 */
public class Adopter {

    public int id;

    public String name;

    public String address;

    public String phoneNumber;

    public String email;

    public boolean trusted;

    /**
     * Default constructor
     */
    public Adopter() {
    }
}
