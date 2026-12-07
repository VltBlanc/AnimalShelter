package app.model;

import java.util.Date;

public class Task {

    public int id;

    public String title;

    public String description;

    public Date startDate;

    public Time time;

    public RecurrenceType recurrence;

    public Date endDate;

    public boolean isSeniorTask;

    public boolean[] weekdays;

    /**
     * Default constructor
     */
    public Task() {
    }
}
