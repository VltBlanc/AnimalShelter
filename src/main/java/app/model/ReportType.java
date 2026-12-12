package app.model;

/**
 * Category of a {@link Report}; it may restrict who can read the report.
 */
public enum ReportType {

    STANDARD,
    MEDICAL,
    INCIDENT,
    CONFIDENTIAL
}
