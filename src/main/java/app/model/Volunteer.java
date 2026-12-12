package app.model;

/**
 * Person who helps the shelter. Base class of {@link Worker} and {@link FosterFamily}.
 */
public abstract class Volunteer {

    public int id;

    public String name;

    public String phone;

    public String email;

    public String availability;

    /**
     * Default constructor
     */
    public Volunteer() {
    }
}
