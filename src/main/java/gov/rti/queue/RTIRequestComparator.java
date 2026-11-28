package gov.rti.queue;

import gov.rti.model.RTIRequest;
import java.util.Comparator;

/**
 * Custom Comparator for RTI PriorityQueue.
 * Orders requests based on:
 * 1. Life & Liberty Urgency (Section 7(1) - 48 Hours)
 * 2. Priority Level (HIGH > MEDIUM > LOW)
 * 3. Proximity to Statutory Deadline (Overdue & shortest remaining time first)
 * 4. Submission Date FIFO tie-breaker
 */
public class RTIRequestComparator implements Comparator<RTIRequest> {

    @Override
    public int compare(RTIRequest r1, RTIRequest r2) {
        if (r1 == null && r2 == null) return 0;
        if (r1 == null) return 1;
        if (r2 == null) return -1;

        // 1. Life & Liberty emergency check
        boolean r1Life = Boolean.TRUE.equals(r1.getIsLifeOrLiberty());
        boolean r2Life = Boolean.TRUE.equals(r2.getIsLifeOrLiberty());
        if (r1Life != r2Life) {
            return r1Life ? -1 : 1; // Life or Liberty comes first (Min-Heap / Higher priority)
        }

        // 2. Priority Level Comparison (HIGH > MEDIUM > LOW)
        int p1Weight = r1.getPriority() != null ? r1.getPriority().getWeight() : 1;
        int p2Weight = r2.getPriority() != null ? r2.getPriority().getWeight() : 1;
        if (p1Weight != p2Weight) {
            return Integer.compare(p2Weight, p1Weight); // Higher weight comes first
        }

        // 3. Deadline Proximity (Fewer remaining days comes first)
        int rem1 = r1.calculateRemainingDays();
        int rem2 = r2.calculateRemainingDays();
        if (rem1 != rem2) {
            return Integer.compare(rem1, rem2); // Ascending order: smallest remaining days first
        }

        // 4. FIFO Tie-breaker: Earlier submission date comes first
        if (r1.getSubmissionDate() != null && r2.getSubmissionDate() != null) {
            return r1.getSubmissionDate().compareTo(r2.getSubmissionDate());
        }

        return 0;
    }
}
