package gov.rti.service.impl;

import gov.rti.model.*;
import gov.rti.model.enums.Priority;
import gov.rti.model.enums.RequestStatus;
import gov.rti.model.enums.Role;
import gov.rti.queue.PriorityQueueManager;
import gov.rti.repository.*;
import gov.rti.service.DeadlineService;
import gov.rti.service.RTIRequestService;
import gov.rti.service.ResendEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.PostConstruct;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class RTIRequestServiceImpl implements RTIRequestService {

    @Autowired
    private RTIRequestRepository requestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private RequestHistoryRepository historyRepository;

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private PriorityQueueManager priorityQueueManager;

    @Autowired
    private DeadlineService deadlineService;

    @Autowired
    private ResendEmailService resendEmailService;

    @PostConstruct
    public void initializeQueueFromDb() {
        try {
            List<RTIRequest> active = requestRepository.findAllActiveForQueue();
            priorityQueueManager.rebuildQueue(active);
            System.out.println("[PriorityQueueManager] Rebuilt queue with " + active.size() + " active RTI requests.");
        } catch (Exception e) {
            System.out.println("[PriorityQueueManager] Initialization notice: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public RTIRequest submitRequest(RTIRequest request, UUID applicantId) {
        User applicant = userRepository.findById(applicantId)
                .orElseThrow(() -> new RuntimeException("Applicant not found"));

        request.setApplicant(applicant);

        // 1. Generate unique government Request ID
        String year = String.valueOf(LocalDateTime.now().getYear());
        long count = requestRepository.count() + 101;
        request.setRequestId(String.format("RTI/%s/%05d", year, count));

        // 2. Set dates & statutory deadline
        request.setSubmissionDate(LocalDateTime.now());
        request.setDeadline(deadlineService.calculateDeadline(Boolean.TRUE.equals(request.getIsLifeOrLiberty())));
        request.setStatus(RequestStatus.SUBMITTED);
        deadlineService.updateRemainingDays(request);

        // 3. Save request
        RTIRequest saved = requestRepository.save(request);

        // 4. Record audit history
        RequestHistory history = new RequestHistory(
                saved, null, RequestStatus.SUBMITTED,
                applicant, applicant.getFullName(), applicant.getRole(),
                "Application registered online. Payment ref: " + request.getFeePaymentRef(),
                "APPLICATION_SUBMITTED"
        );
        historyRepository.save(history);

        // 5. Enqueue in Java PriorityQueue
        priorityQueueManager.enqueue(saved);

        // 6. Send transactional confirmation email
        resendEmailService.sendSubmissionConfirmation(
                applicant.getEmail(),
                applicant.getFullName(),
                saved.getRequestId(),
                saved.getSubject(),
                saved.getDeadline().format(DateTimeFormatter.ofPattern("dd-MMM-yyyy"))
        );

        return saved;
    }

    @Override
    public RTIRequest getRequestById(UUID id) {
        RTIRequest req = requestRepository.findById(id).orElse(null);
        if (req != null) {
            req.calculateRemainingDays();
        }
        return req;
    }

    @Override
    public RTIRequest getRequestByRequestId(String requestId) {
        RTIRequest req = requestRepository.findByRequestId(requestId).orElse(null);
        if (req != null) {
            req.calculateRemainingDays();
        }
        return req;
    }

    @Override
    public List<RTIRequest> getAllRequests() {
        List<RTIRequest> list = requestRepository.findAll();
        list.forEach(RTIRequest::calculateRemainingDays);
        return list;
    }

    @Override
    public List<RTIRequest> getRequestsByApplicant(UUID applicantId) {
        List<RTIRequest> list = requestRepository.findByApplicantId(applicantId);
        list.forEach(RTIRequest::calculateRemainingDays);
        return list;
    }

    @Override
    public List<RTIRequest> getRequestsByOfficer(UUID officerId) {
        List<RTIRequest> list = requestRepository.findByAssignedOfficerId(officerId);
        list.forEach(RTIRequest::calculateRemainingDays);
        return list;
    }

    @Override
    public List<RTIRequest> getRequestsByDepartment(UUID departmentId) {
        List<RTIRequest> list = requestRepository.findByDepartmentId(departmentId);
        list.forEach(RTIRequest::calculateRemainingDays);
        return list;
    }

    @Override
    @Transactional
    public RTIRequest assignOfficer(UUID requestId, UUID officerId, User actor) {
        RTIRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        User officer = userRepository.findById(officerId)
                .orElseThrow(() -> new RuntimeException("Officer not found"));

        RequestStatus prev = req.getStatus();
        req.setAssignedOfficer(officer);
        if (req.getStatus() == RequestStatus.SUBMITTED) {
            req.setStatus(RequestStatus.ASSIGNED);
        }
        req.setUpdatedAt(LocalDateTime.now());
        RTIRequest updated = requestRepository.save(req);

        // Record history
        historyRepository.save(new RequestHistory(
                req, prev, req.getStatus(), actor, actor.getFullName(), actor.getRole(),
                "Assigned to CPIO: " + officer.getFullName(), "OFFICER_ASSIGNED"
        ));

        priorityQueueManager.enqueue(updated);
        return updated;
    }

    @Override
    @Transactional
    public RTIRequest updateStatus(UUID requestId, RequestStatus newStatus, String remarks, User actor) {
        RTIRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        RequestStatus prev = req.getStatus();
        req.setStatus(newStatus);
        req.setUpdatedAt(LocalDateTime.now());
        if (newStatus == RequestStatus.COMPLETED) {
            req.setCompletedAt(LocalDateTime.now());
            priorityQueueManager.remove(req.getId());
        } else {
            priorityQueueManager.enqueue(req);
        }

        RTIRequest updated = requestRepository.save(req);

        historyRepository.save(new RequestHistory(
                req, prev, newStatus, actor, actor.getFullName(), actor.getRole(),
                remarks, "STATUS_UPDATED"
        ));

        return updated;
    }

    @Override
    @Transactional
    public RTIRequest updatePriority(UUID requestId, Priority priority, String remarks, User actor) {
        RTIRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        Priority oldPriority = req.getPriority();
        req.setPriority(priority);
        req.setUpdatedAt(LocalDateTime.now());
        RTIRequest updated = requestRepository.save(req);

        historyRepository.save(new RequestHistory(
                req, req.getStatus(), req.getStatus(), actor, actor.getFullName(), actor.getRole(),
                String.format("Priority updated from %s to %s. Reason: %s", oldPriority, priority, remarks),
                "PRIORITY_CHANGED"
        ));

        // Re-enqueue to update position in PriorityQueue
        priorityQueueManager.enqueue(updated);
        return updated;
    }

    @Override
    @Transactional
    public RTIRequest submitOfficialReply(UUID requestId, String replySummary, String documentUrl, User actor) {
        RTIRequest req = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        req.setOfficialReplySummary(replySummary);
        req.setStatus(RequestStatus.COMPLETED);
        req.setCompletedAt(LocalDateTime.now());
        req.setUpdatedAt(LocalDateTime.now());

        if (documentUrl != null && !documentUrl.isEmpty()) {
            Document doc = new Document(req, actor, "Official_RTI_Reply.pdf", "application/pdf", 102400L, documentUrl, "OFFICIAL_REPLY", replySummary);
            documentRepository.save(doc);
        }

        RTIRequest updated = requestRepository.save(req);
        priorityQueueManager.remove(req.getId());

        historyRepository.save(new RequestHistory(
                req, RequestStatus.REPLY_PREPARED, RequestStatus.COMPLETED,
                actor, actor.getFullName(), actor.getRole(),
                "Official reply and certified documents issued. Request marked COMPLETED.", "OFFICIAL_REPLY_ISSUED"
        ));

        return updated;
    }

    @Override
    public Map<String, Object> getDashboardStatistics() {
        Map<String, Object> stats = new HashMap<>();
        List<RTIRequest> all = requestRepository.findAll();

        long total = all.size();
        long pending = 0;
        long inProgress = 0;
        long completed = 0;
        long overdue = 0;
        long escalated = 0;
        long highPriority = 0;

        Map<String, Integer> deptMap = new HashMap<>();
        Map<String, Integer> statusMap = new HashMap<>();
        Map<String, Integer> priorityMap = new HashMap<>();

        for (RTIRequest r : all) {
            r.calculateRemainingDays();

            // Status counts
            if (r.getStatus() == RequestStatus.COMPLETED) {
                completed++;
            } else if (r.getStatus() == RequestStatus.IN_PROGRESS || r.getStatus() == RequestStatus.UNDER_REVIEW) {
                inProgress++;
            } else {
                pending++;
            }

            if (Boolean.TRUE.equals(r.getIsOverdue()) || (r.getRemainingDays() != null && r.getRemainingDays() < 0 && r.getStatus() != RequestStatus.COMPLETED)) {
                overdue++;
            }

            if (Boolean.TRUE.equals(r.getIsEscalated()) || r.getStatus() == RequestStatus.ESCALATED) {
                escalated++;
            }

            if (r.getPriority() == Priority.HIGH || Boolean.TRUE.equals(r.getIsLifeOrLiberty())) {
                highPriority++;
            }

            // Department stats
            String deptName = r.getDepartment() != null ? r.getDepartment().getName() : "Unassigned";
            deptMap.put(deptName, deptMap.getOrDefault(deptName, 0) + 1);

            // Status stats
            String statusName = r.getStatus() != null ? r.getStatus().getDisplayName() : "Unknown";
            statusMap.put(statusName, statusMap.getOrDefault(statusName, 0) + 1);

            // Priority stats
            String prioName = r.getPriority() != null ? r.getPriority().name() : "MEDIUM";
            priorityMap.put(prioName, priorityMap.getOrDefault(prioName, 0) + 1);
        }

        stats.put("totalRequests", total);
        stats.put("pendingRequests", pending);
        stats.put("inProgressRequests", inProgress);
        stats.put("completedRequests", completed);
        stats.put("overdueRequests", overdue);
        stats.put("escalatedRequests", escalated);
        stats.put("highPriorityRequests", highPriority);
        stats.put("departmentDistribution", deptMap);
        stats.put("statusDistribution", statusMap);
        stats.put("priorityDistribution", priorityMap);
        stats.put("queueMetrics", priorityQueueManager.getQueueMetrics());

        return stats;
    }

    @Override
    public List<RTIRequest> searchRequests(String query, String status, String priority, UUID departmentId) {
        List<RTIRequest> all = requestRepository.findAll();
        List<RTIRequest> filtered = new ArrayList<>();

        for (RTIRequest r : all) {
            r.calculateRemainingDays();
            boolean matches = true;

            if (query != null && !query.trim().isEmpty()) {
                String q = query.toLowerCase();
                boolean qMatch = r.getRequestId().toLowerCase().contains(q) ||
                        r.getSubject().toLowerCase().contains(q) ||
                        (r.getApplicant() != null && r.getApplicant().getFullName().toLowerCase().contains(q));
                if (!qMatch) matches = false;
            }

            if (status != null && !status.isEmpty() && !"ALL".equalsIgnoreCase(status)) {
                if (r.getStatus() == null || !r.getStatus().name().equalsIgnoreCase(status)) {
                    matches = false;
                }
            }

            if (priority != null && !priority.isEmpty() && !"ALL".equalsIgnoreCase(priority)) {
                if (r.getPriority() == null || !r.getPriority().name().equalsIgnoreCase(priority)) {
                    matches = false;
                }
            }

            if (departmentId != null) {
                if (r.getDepartment() == null || !departmentId.equals(r.getDepartment().getId())) {
                    matches = false;
                }
            }

            if (matches) {
                filtered.add(r);
            }
        }

        return filtered;
    }
}
