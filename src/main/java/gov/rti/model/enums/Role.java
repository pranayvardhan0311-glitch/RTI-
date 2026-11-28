package gov.rti.model.enums;

public enum Role {
    APPLICANT("Citizen Applicant"),
    OFFICER("Central Public Information Officer (CPIO)"),
    ADMIN("Nodal Administrator");

    private final String displayTitle;

    Role(String displayTitle) {
        this.displayTitle = displayTitle;
    }

    public String getDisplayTitle() {
        return displayTitle;
    }
}
