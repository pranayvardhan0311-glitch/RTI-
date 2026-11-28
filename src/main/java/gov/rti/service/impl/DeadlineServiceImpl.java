package gov.rti.service.impl;

import gov.rti.model.RTIRequest;
import gov.rti.model.enums.RequestStatus;
import gov.rti.repository.RTIRequestRepository;
import gov.rti.service.DeadlineService;
import gov.rti.service.EscalationService;
import gov.rti.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DeadlineServiceImpl implements DeadlineService {

    @Autowired
    private RTIRequestRepository requestRepository;

    @Autowired
    private EscalationService escalationService;

    @Autowired
    private NotificationService notificationService;

    @Override
    public LocalDateTime calculateDeadline(boolean isLifeOrLiberty) {
        LocalDateTime now = LocalDateTime.now();
        if (isLifeOrLiberty) {
            // RTI Act 2005 Section 7(1) Proviso: 48 hours for life or liberty
            return now.plusHours(48);
        }
        // Standard statutory period: 30 calendar days
        return now.plusDays(30);
    }

    @Override
    public int updateRemainingDays(RTIRequest request) {
        if (request == null || request.getDeadline() == null) {
            return 30;
        }
        LocalDateTime now = LocalDateTime.now();
        long days = Duration.between(now, request.getDeadline()).toDays();
        int rem = (int) days;
        request.setRemainingDays(rem);

        if (rem < 0 && request.getStatus() != RequestStatus.COMPLETED) {
            request.setIsOverdue(true);
        }
        return rem;
    }

    @Override
    @Transactional
    @Scheduled(cron = "0 0 0 * * ?") // Daily midnight check
    public List<RTIRequest> detectAndMarkOverdueRequests() {
        LocalDateTime now = LocalDateTime.now();
        List<RTIRequest> newlyOverdue = requestRepository.findNewlyOverdueRequests(now);
        List<RTIRequest> escalatedList = new ArrayList<>();

        for (RTIRequest req : newlyOverdue) {
            req.setIsOverdue(true);
            req.setStatus(RequestStatus.OVERDUE);
            req.setIsEscalated(true);
            requestRepository.save(req);

            // Create statutory escalation record for First Appellate Authority
            escalationService.escalateOverdueRequest(req,
                    "Statutory deadline elapsed under RTI Act 2005. Automatically escalated to First Appellate Authority.");

            // Notify citizen & officer
            if (req.getApplicant() != null) {
                notificationService.sendNotification(req.getApplicant(), req,
                        "RTI Request Overdue & Escalated",
                        "Your RTI request " + req.getRequestId() + " has exceeded the 30-day statutory deadline and is escalated to the First Appellate Authority.",
                        "ESCALATION");
            }
            if (req.getAssignedOfficer() != null) {
                notificationService.sendNotification(req.getAssignedOfficer(), req,
                        "OVERDUE ALERT: RTI " + req.getRequestId(),
                        "Mandatory disposal timeframe exceeded for " + req.getRequestId() + ". Escalation record opened.",
                        "OVERDUE_ALERT");
            }

            escalatedList.add(req);
        }
        return escalatedList;
    }

    @Override
    public List<RTIRequest> getApproachingDeadlineRequests() {
        List<RTIRequest> allActive = requestRepository.findAllActiveForQueue();
        List<RTIRequest> approaching = new ArrayList<>();
        for (RTIRequest req : allActive) {
            int rem = updateRemainingDays(req);
            if (rem >= 0 && rem <= 5) {
                approaching.add(req);
            }
        }
        return approaching;
    }

    @Override
    public void sendDeadlineReminders() {
        List<RTIRequest> approaching = getApproachingDeadlineRequests();
        for (RTIRequest req : approaching) {
            if (req.getAssignedOfficer() != null) {
                notificationService.sendNotification(req.getAssignedOfficer(), req,
                        "Approaching Deadline Warning: " + req.getRequestId(),
                        "Only " + req.getRemainingDays() + " days remaining before statutory breach under RTI Act 2005.",
                        "DEADLINE_WARNING");
            }
        }
    }
}
