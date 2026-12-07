package app.model;

import java.time.LocalDate;

/**
 * Single occurrence of a {@link Task} on a given date, with its completion status.
 */
public class TaskOccurrence {

    public LocalDate date;

    public boolean completed;

    /**
     * Default constructor
     */
    public TaskOccurrence() {
    }
}
