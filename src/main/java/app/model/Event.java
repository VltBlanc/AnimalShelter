package app.model;

import java.time.LocalDateTime;

/**
 * Scheduled event of the shelter calendar (adoption day, vet visit, meeting...),
 * with a start and an end date-time.
 */
public class Event {

    public int id;

    public String title;

    public LocalDateTime start;

    public LocalDateTime end;

    public String description;

    public String location;

    /**
     * Default constructor
     */
    public Event() {
    }
}
