package gov.rti.model;

import gov.rti.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

/**
 * Subclass: Applicant
 * Demonstrates OOP Inheritance and Polymorphic Method Overriding.
 */
@Entity
@DiscriminatorValue("APPLICANT")
@Getter
@Setter
public class Applicant extends User {

    @Column(name = "is_bpl")
    private Boolean isBpl = false;

    @Column(name = "bpl_card_no")
    private String bplCardNo;

    public Applicant() {
        super();
        setRole(Role.APPLICANT);
    }

    public Applicant(String email, String password, String fullName, String phone, String address, Boolean isBpl, String bplCardNo) {
        super(email, password, fullName, Role.APPLICANT, phone, address);
        this.isBpl = isBpl != null ? isBpl : false;
        this.bplCardNo = bplCardNo;
    }

    @Override
    public String getRoleDescription() {
        return "Citizen Applicant empowered under RTI Act 2005 Section 6(1) to seek public records.";
    }

    @Override
    public boolean hasPermission(String action) {
        return "SUBMIT_RTI".equalsIgnoreCase(action) ||
               "VIEW_OWN_RTI".equalsIgnoreCase(action) ||
               "TRACK_RTI".equalsIgnoreCase(action) ||
               "UPLOAD_SUPPORTING_DOC".equalsIgnoreCase(action);
    }

    public boolean isEligibleForFeeExemption() {
        return Boolean.TRUE.equals(this.isBpl) && this.bplCardNo != null && !this.bplCardNo.trim().isEmpty();
    }
}
