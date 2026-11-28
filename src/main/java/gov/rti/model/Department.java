package gov.rti.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Department Entity
 * Represents Ministries, Departments, and Public Authorities under RTI Act 2005.
 */
@Entity
@Table(name = "departments")
@Getter
@Setter
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "nodal_officer_name")
    private String nodalOfficerName;

    @Column(name = "nodal_officer_email")
    private String nodalOfficerEmail;

    @Column(name = "contact_phone")
    private String contactPhone;

    @Column(columnDefinition = "TEXT")
    private String address;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Department() {
    }

    public Department(String code, String name, String description, String nodalOfficerName, String nodalOfficerEmail, String contactPhone, String address) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.nodalOfficerName = nodalOfficerName;
        this.nodalOfficerEmail = nodalOfficerEmail;
        this.contactPhone = contactPhone;
        this.address = address;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
}
