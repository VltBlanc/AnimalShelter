package app.model;

import java.time.LocalDate;

/**
 * Message shown to the shelter staff, for example when an animal weight or age
 * needs attention or when a role changes.
 */
public class Notification {

    public int id;

    public LocalDate date;

    public NotificationType type;

    public String text;

    /**
     * Default constructor
     */
    public Notification() {
    }
}
