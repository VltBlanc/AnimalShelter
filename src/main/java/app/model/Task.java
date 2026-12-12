package app.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Job to be done by the shelter staff, either once or weekly on the selected
 * {@code weekdays}, between {@code startDate} and {@code endDate}.
 */
public class Task {

    public int id;

    public String title;

    public String description;

    public LocalDate startDate;

    public LocalTime time;

    public RecurrenceType recurrence;

    public LocalDate endDate;

    public boolean isSeniorTask;

    // TODO(team): define the day order of weekdays (7 entries, starting on Monday?).
    public boolean[] weekdays;

    /**
     * Default constructor
     */
    public Task() {
    }
}
