package gov.rti.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Escalation Entity
 * Tracks statutory escalation to First Appellate Authority (FAA) under RTI Act 2005 Section 19(1).
 */
@Entity
@Table(name = "escalations")
@Getter
@Setter
public class Escalation {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "request_id", nullable = false)
    private RTIRequest request;

    @Column(name = "escalation_level")
    private String escalationLevel = "FIRST_APPELLATE_AUTHORITY";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "escalated_by")
    @JsonIgnore
    private User escalatedBy;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "escalated_to_officer_id")
    private User escalatedToOfficer;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(length = 50)
    private String status = "PENDING_FAA_REVIEW"; // PENDING_FAA_REVIEW, IN_HEARING, RESOLVED, DISMISSED

    @Column(name = "resolution_remarks", columnDefinition = "TEXT")
    private String resolutionRemarks;

    @Column(name = "escalated_at")
    private LocalDateTime escalatedAt = LocalDateTime.now();

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    public Escalation() {
    }

    public Escalation(RTIRequest request, User escalatedBy, User escalatedToOfficer, String reason) {
        this.request = request;
        this.escalatedBy = escalatedBy;
        this.escalatedToOfficer = escalatedToOfficer;
        this.reason = reason;
        this.status = "PENDING_FAA_REVIEW";
        this.escalatedAt = LocalDateTime.now();
    }
}
