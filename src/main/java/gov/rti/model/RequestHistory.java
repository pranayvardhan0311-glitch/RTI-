package gov.rti.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import gov.rti.model.enums.RequestStatus;
import gov.rti.model.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * RequestHistory Entity
 * Immutable audit trail of every status change, action, and officer remark.
 */
@Entity
@Table(name = "request_history")
@Getter
@Setter
public class RequestHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    @JsonIgnore
    private RTIRequest request;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status")
    private RequestStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false)
    private RequestStatus newStatus;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actor_id")
    @JsonIgnore
    private User actor;

    @Column(name = "actor_name", nullable = false)
    private String actorName;

    @Enumerated(EnumType.STRING)
    @Column(name = "actor_role", nullable = false)
    private Role actorRole;

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "action_type", nullable = false)
    private String actionType;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public RequestHistory() {
    }

    public RequestHistory(RTIRequest request, RequestStatus previousStatus, RequestStatus newStatus,
                          User actor, String actorName, Role actorRole, String remarks, String actionType) {
        this.request = request;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.actor = actor;
        this.actorName = actorName;
        this.actorRole = actorRole;
        this.remarks = remarks;
        this.actionType = actionType;
        this.createdAt = LocalDateTime.now();
    }
}
