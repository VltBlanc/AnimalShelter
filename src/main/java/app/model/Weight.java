package app.model;

import java.time.LocalDate;

/**
 * Weight measurement of an animal at a given date, used to follow its evolution.
 */
public class Weight {

    public int id;

    public double value;

    public LocalDate date;

    /**
     * Default constructor
     */
    public Weight() {
    }
}
