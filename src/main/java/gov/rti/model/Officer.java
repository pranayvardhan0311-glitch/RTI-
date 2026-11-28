package gov.rti.model;

import gov.rti.model.enums.Role;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

/**
 * Subclass: Officer (Central Public Information Officer - CPIO)
 * Demonstrates OOP Inheritance and Department Association.
 */
@Entity
@DiscriminatorValue("OFFICER")
@Getter
@Setter
public class Officer extends User {

    @ManyToOne
    @JoinColumn(name = "department_id")
    private Department department;

    private String designation;

    @Column(name = "employee_id")
    private String employeeId;

    public Officer() {
        super();
        setRole(Role.OFFICER);
    }

    public Officer(String email, String password, String fullName, String phone, String address,
                   Department department, String designation, String employeeId) {
        super(email, password, fullName, Role.OFFICER, phone, address);
        this.department = department;
        this.designation = designation;
        this.employeeId = employeeId;
    }

    @Override
    public String getRoleDescription() {
        return String.format("CPIO [%s] - %s (Emp ID: %s)",
                designation != null ? designation : "Officer",
                department != null ? department.getName() : "Unassigned Department",
                employeeId != null ? employeeId : "N/A");
    }

    @Override
    public boolean hasPermission(String action) {
        return "VIEW_ASSIGNED_RTI".equalsIgnoreCase(action) ||
               "UPDATE_STATUS".equalsIgnoreCase(action) ||
               "CHANGE_PRIORITY".equalsIgnoreCase(action) ||
               "ADD_REMARKS".equalsIgnoreCase(action) ||
               "UPLOAD_OFFICIAL_REPLY".equalsIgnoreCase(action) ||
               "VIEW_QUEUE".equalsIgnoreCase(action) ||
               "HANDLE_ESCALATION".equalsIgnoreCase(action);
    }
}
