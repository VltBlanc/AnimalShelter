package app.model;

import java.time.LocalDate;

/**
 * Written report about the shelter activity or an animal (standard, medical,
 * incident or confidential).
 */
public class Report {

    public int id;

    public String name;

    public LocalDate date;

    public ReportType type;

    public String content;

    /**
     * Default constructor
     */
    public Report() {
    }
}
