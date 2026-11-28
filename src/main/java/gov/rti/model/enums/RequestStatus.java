package gov.rti.model.enums;

public enum RequestStatus {
    SUBMITTED("Submitted", "Application received and acknowledged"),
    ASSIGNED("Assigned", "Assigned to concerned CPIO"),
    UNDER_REVIEW("Under Review", "Records & files being verified"),
    IN_PROGRESS("In Progress", "Information being collated from field offices"),
    REPLY_PREPARED("Reply Prepared", "Official response drafted for dispatch"),
    COMPLETED("Completed", "Official reply and documents dispatched"),
    OVERDUE("Overdue", "Statutory deadline exceeded - flagged for action"),
    ESCALATED("Escalated", "Escalated to First Appellate Authority (FAA)");

    private final String displayName;
    private final String description;

    RequestStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public boolean isTerminal() {
        return this == COMPLETED;
    }

    public boolean isActionRequired() {
        return this == OVERDUE || this == ESCALATED || this == SUBMITTED;
    }
}
