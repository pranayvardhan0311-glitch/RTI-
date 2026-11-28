package gov.rti.model;

import gov.rti.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

/**
 * Subclass: Admin (Nodal Central Administrator)
 * Demonstrates OOP Inheritance and Full Administrative Permissions.
 */
@Entity
@DiscriminatorValue("ADMIN")
@Getter
@Setter
public class Admin extends User {

    @Column(name = "admin_level")
    private String adminLevel = "NATIONAL_PORTAL_ADMIN";

    public Admin() {
        super();
        setRole(Role.ADMIN);
    }

    public Admin(String email, String password, String fullName, String phone, String address, String adminLevel) {
        super(email, password, fullName, Role.ADMIN, phone, address);
        this.adminLevel = adminLevel != null ? adminLevel : "NATIONAL_PORTAL_ADMIN";
    }

    @Override
    public String getRoleDescription() {
        return "National RTI Nodal Administrator with full oversight across all Ministries and Departments.";
    }

    @Override
    public boolean hasPermission(String action) {
        // Admin possesses all privileges
        return true;
    }
}
