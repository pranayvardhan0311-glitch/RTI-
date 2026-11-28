package gov.rti.controller;

import gov.rti.model.Escalation;
import gov.rti.model.User;
import gov.rti.repository.UserRepository;
import gov.rti.service.EscalationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/escalations")
public class EscalationController {

    @Autowired
    private EscalationService escalationService;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<Escalation>> getPending() {
        return ResponseEntity.ok(escalationService.getPendingEscalations());
    }

    @GetMapping("/request/{requestId}")
    public ResponseEntity<List<Escalation>> getByRequest(@PathVariable UUID requestId) {
        return ResponseEntity.ok(escalationService.getEscalationsByRequest(requestId));
    }

    @PostMapping("/appeal")
    public ResponseEntity<?> fileAppeal(@RequestBody Map<String, String> payload) {
        UUID requestId = UUID.fromString(payload.get("requestId"));
        UUID applicantId = UUID.fromString(payload.get("applicantId"));
        String reason = payload.get("reason");

        Escalation esc = escalationService.fileApplicantAppeal(requestId, applicantId, reason);
        return ResponseEntity.ok(esc);
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<?> resolveEscalation(@PathVariable UUID id, @RequestBody Map<String, String> payload) {
        String remarks = payload.get("resolutionRemarks");
        UUID officerId = payload.get("officerId") != null ? UUID.fromString(payload.get("officerId")) : null;
        User officer = officerId != null ? userRepository.findById(officerId).orElse(null) : null;

        Escalation resolved = escalationService.resolveEscalation(id, remarks, officer);
        return ResponseEntity.ok(resolved);
    }
}
