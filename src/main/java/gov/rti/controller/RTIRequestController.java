package gov.rti.controller;

import gov.rti.model.Department;
import gov.rti.model.RTIRequest;
import gov.rti.model.User;
import gov.rti.model.enums.Priority;
import gov.rti.model.enums.RequestStatus;
import gov.rti.repository.DepartmentRepository;
import gov.rti.repository.RequestHistoryRepository;
import gov.rti.repository.UserRepository;
import gov.rti.service.RTIRequestService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/requests")
public class RTIRequestController {

    @Autowired
    private RTIRequestService rtiRequestService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private RequestHistoryRepository historyRepository;

    @PostMapping
    public ResponseEntity<?> submitRequest(@RequestBody Map<String, Object> payload) {
        String applicantIdStr = (String) payload.get("applicantId");
        if (applicantIdStr == null) {
            return ResponseEntity.badRequest().body(Collections.singletonMap("message", "applicantId is required"));
        }

        UUID applicantId = UUID.fromString(applicantIdStr);
        String departmentIdStr = (String) payload.get("departmentId");
        Department department = departmentRepository.findById(UUID.fromString(departmentIdStr))
                .orElseThrow(() -> new RuntimeException("Department not found"));

        RTIRequest req = new RTIRequest();
        req.setSubject((String) payload.get("subject"));
        req.setDescription((String) payload.get("description"));
        req.setCategory((String) payload.getOrDefault("category", "General Information"));
        req.setDepartment(department);

        String priorityStr = (String) payload.getOrDefault("priority", "MEDIUM");
        req.setPriority(Priority.valueOf(priorityStr));

        req.setIsLifeOrLiberty(Boolean.TRUE.equals(payload.get("isLifeOrLiberty")));
        if (Boolean.TRUE.equals(req.getIsLifeOrLiberty())) {
            req.setPriority(Priority.HIGH);
        }

        if (payload.get("feeAmount") != null) {
            req.setFeeAmount(new BigDecimal(payload.get("feeAmount").toString()));
        }
        req.setFeePaymentRef((String) payload.getOrDefault("feePaymentRef", "ONLINE_PORTAL_RECEIPT"));

        RTIRequest saved = rtiRequestService.submitRequest(req, applicantId);
        return ResponseEntity.ok(saved);
    }

    @GetMapping
    public ResponseEntity<List<RTIRequest>> getAllRequests(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String priority,
            @RequestParam(required = false) UUID departmentId,
            @RequestParam(required = false) UUID applicantId,
            @RequestParam(required = false) UUID officerId) {

        if (applicantId != null) {
            return ResponseEntity.ok(rtiRequestService.getRequestsByApplicant(applicantId));
        }
        if (officerId != null) {
            return ResponseEntity.ok(rtiRequestService.getRequestsByOfficer(officerId));
        }
        if (departmentId != null) {
            return ResponseEntity.ok(rtiRequestService.getRequestsByDepartment(departmentId));
        }
        if (query != null || status != null || priority != null) {
            return ResponseEntity.ok(rtiRequestService.searchRequests(query, status, priority, departmentId));
        }
        return ResponseEntity.ok(rtiRequestService.getAllRequests());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable UUID id) {
        RTIRequest req = rtiRequestService.getRequestById(id);
        if (req == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(req);
    }

    @GetMapping("/track/{requestId}")
    public ResponseEntity<?> trackByRequestId(@PathVariable String requestId) {
        RTIRequest req = rtiRequestService.getRequestByRequestId(requestId);
        if (req == null) {
            return ResponseEntity.status(404).body(Collections.singletonMap("message", "No RTI request found matching ID: " + requestId));
        }
        Map<String, Object> resp = new HashMap<>();
        resp.put("request", req);
        resp.put("history", historyRepository.findByRequestIdOrderByCreatedAtDesc(req.getId()));
        return ResponseEntity.ok(resp);
    }

    @PutMapping("/{id}/assign")
    public ResponseEntity<?> assignOfficer(@PathVariable UUID id, @RequestBody Map<String, String> payload) {
        UUID officerId = UUID.fromString(payload.get("officerId"));
        UUID actorId = UUID.fromString(payload.get("actorId"));
        User actor = userRepository.findById(actorId).orElse(null);

        RTIRequest updated = rtiRequestService.assignOfficer(id, officerId, actor);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable UUID id, @RequestBody Map<String, String> payload) {
        RequestStatus newStatus = RequestStatus.valueOf(payload.get("status"));
        String remarks = payload.getOrDefault("remarks", "Status updated by public officer");
        UUID actorId = UUID.fromString(payload.get("actorId"));
        User actor = userRepository.findById(actorId).orElse(null);

        RTIRequest updated = rtiRequestService.updateStatus(id, newStatus, remarks, actor);
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/{id}/priority")
    public ResponseEntity<?> updatePriority(@PathVariable UUID id, @RequestBody Map<String, String> payload) {
        Priority priority = Priority.valueOf(payload.get("priority"));
        String remarks = payload.getOrDefault("remarks", "Priority adjusted based on public sensitivity/deadline");
        UUID actorId = UUID.fromString(payload.get("actorId"));
        User actor = userRepository.findById(actorId).orElse(null);

        RTIRequest updated = rtiRequestService.updatePriority(id, priority, remarks, actor);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/reply")
    public ResponseEntity<?> submitOfficialReply(@PathVariable UUID id, @RequestBody Map<String, String> payload) {
        String replySummary = payload.get("replySummary");
        String docUrl = payload.get("documentUrl");
        UUID actorId = UUID.fromString(payload.get("actorId"));
        User actor = userRepository.findById(actorId).orElse(null);

        RTIRequest updated = rtiRequestService.submitOfficialReply(id, replySummary, docUrl, actor);
        return ResponseEntity.ok(updated);
    }
}
