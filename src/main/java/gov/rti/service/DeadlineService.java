package gov.rti.service;

import gov.rti.model.RTIRequest;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service Interface: DeadlineService
 * Handles statutory RTI Act 2005 calculation and overdue monitoring.
 */
public interface DeadlineService {

    LocalDateTime calculateDeadline(boolean isLifeOrLiberty);

    int updateRemainingDays(RTIRequest request);

    List<RTIRequest> detectAndMarkOverdueRequests();

    List<RTIRequest> getApproachingDeadlineRequests();

    void sendDeadlineReminders();
}
