package gov.rti.model;

import gov.rti.model.enums.Priority;
import gov.rti.model.enums.RequestStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * RTIRequest Entity
 * Core domain class representing a citizen RTI petition.
 * Implements Comparable for Java PriorityQueue sorting.
 */
@Entity
@Table(name = "rti_requests")
@Getter
@Setter
public class RTIRequest implements Comparable<RTIRequest> {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(name = "request_id", unique = true, nullable = false, length = 50)
    private String requestId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "applicant_id", nullable = false)
    private User applicant;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "assigned_officer_id")
    private User assignedOfficer;

    @Column(nullable = false, length = 300)
    private String subject;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String category = "General Information";

    @Column(name = "is_life_or_liberty")
    private Boolean isLifeOrLiberty = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority = Priority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.SUBMITTED;

    @Column(name = "submission_date")
    private LocalDateTime submissionDate = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime deadline;

    @Column(name = "remaining_days")
    private Integer remainingDays;

    @Column(name = "is_overdue")
    private Boolean isOverdue = false;

    @Column(name = "is_escalated")
    private Boolean isEscalated = false;

    @Column(name = "fee_amount")
    private BigDecimal feeAmount = new BigDecimal("10.00");

    @Column(name = "fee_payment_ref")
    private String feePaymentRef;

    @Column(name = "official_reply_summary", columnDefinition = "TEXT")
    private String officialReplySummary;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RequestHistory> history = new ArrayList<>();

    @OneToMany(mappedBy = "request", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Document> documents = new ArrayList<>();

    public RTIRequest() {
    }

    /**
     * Helper to compute dynamic remaining days until statutory deadline.
     */
    public int calculateRemainingDays() {
        if (this.deadline == null) {
            return 30;
        }
        LocalDateTime now = LocalDateTime.now();
        long days = Duration.between(now, this.deadline).toDays();
        this.remainingDays = (int) days;
        this.isOverdue = days < 0 && this.status != RequestStatus.COMPLETED;
        return this.remainingDays;
    }

    /**
     * Determines whether the request is approaching deadline (<= 5 days remaining).
     */
    public boolean isApproachingDeadline() {
        int rem = calculateRemainingDays();
        return rem >= 0 && rem <= 5 && this.status != RequestStatus.COMPLETED;
    }

    /**
     * Calculates effective queue score for PriorityQueue ordering.
     * High Priority: 3000 points
     * Medium Priority: 2000 points
     * Low Priority: 1000 points
     * Life & Liberty bonus: +5000 points (immediate urgency under RTI Sec 7(1))
     * Urgency bonus: Inversely proportional to remaining days.
     */
    public double calculateQueueScore() {
        double score = 0.0;

        // 1. Life or Liberty flag (absolute statutory urgency)
        if (Boolean.TRUE.equals(this.isLifeOrLiberty)) {
            score += 5000.0;
        }

        // 2. Priority weight
        if (this.priority != null) {
            score += this.priority.getWeight() * 1000.0;
        }

        // 3. Proximity to deadline (fewer days remaining increases queue score)
        int rem = calculateRemainingDays();
        if (rem <= 0) {
            // Overdue requests get highest deadline acceleration
            score += 2500.0 + Math.abs(rem) * 50.0;
        } else {
            score += Math.max(0, (30 - rem) * 30.0);
        }

        return score;
    }

    /**
     * Comparable implementation for Java PriorityQueue.
     * Natural order sorts highest queue score first (Max-Heap order).
     */
    @Override
    public int compareTo(RTIRequest other) {
        if (other == null) {
            return -1;
        }
        // Higher score comes first in PriorityQueue
        int scoreCompare = Double.compare(other.calculateQueueScore(), this.calculateQueueScore());
        if (scoreCompare != 0) {
            return scoreCompare;
        }
        // Secondary tie-breaker: FIFO by submission date
        if (this.submissionDate != null && other.getSubmissionDate() != null) {
            return this.submissionDate.compareTo(other.getSubmissionDate());
        }
        return 0;
    }
}
