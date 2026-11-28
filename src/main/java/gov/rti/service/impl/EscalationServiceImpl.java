package gov.rti.service.impl;

import gov.rti.model.Escalation;
import gov.rti.model.RTIRequest;
import gov.rti.model.User;
import gov.rti.model.enums.RequestStatus;
import gov.rti.repository.EscalationRepository;
import gov.rti.repository.RTIRequestRepository;
import gov.rti.service.EscalationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class EscalationServiceImpl implements EscalationService {

    @Autowired
    private EscalationRepository escalationRepository;

    @Autowired
    private RTIRequestRepository requestRepository;

    @Override
    @Transactional
    public Escalation escalateOverdueRequest(RTIRequest request, String reason) {
        Escalation escalation = new Escalation();
        escalation.setRequest(request);
        escalation.setEscalationLevel("FIRST_APPELLATE_AUTHORITY");
        escalation.setReason(reason);
        escalation.setStatus("PENDING_FAA_REVIEW");
        escalation.setEscalatedAt(LocalDateTime.now());

        request.setIsEscalated(true);
        request.setStatus(RequestStatus.ESCALATED);
        requestRepository.save(request);

        return escalationRepository.save(escalation);
    }

    @Override
    @Transactional
    public Escalation fileApplicantAppeal(UUID requestId, UUID applicantId, String appealReason) {
        RTIRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));

        Escalation escalation = new Escalation();
        escalation.setRequest(request);
        escalation.setEscalationLevel("FIRST_APPELLATE_AUTHORITY");
        escalation.setReason("Citizen Appeal filed under Section 19(1): " + appealReason);
        escalation.setStatus("PENDING_FAA_REVIEW");
        escalation.setEscalatedAt(LocalDateTime.now());

        request.setIsEscalated(true);
        request.setStatus(RequestStatus.ESCALATED);
        requestRepository.save(request);

        return escalationRepository.save(escalation);
    }

    @Override
    @Transactional
    public Escalation resolveEscalation(UUID escalationId, String resolutionRemarks, User officer) {
        Escalation escalation = escalationRepository.findById(escalationId)
                .orElseThrow(() -> new RuntimeException("Escalation record not found"));

        escalation.setStatus("RESOLVED");
        escalation.setResolutionRemarks(resolutionRemarks);
        escalation.setResolvedAt(LocalDateTime.now());
        if (officer != null) {
            escalation.setEscalatedToOfficer(officer);
        }

        return escalationRepository.save(escalation);
    }

    @Override
    public List<Escalation> getPendingEscalations() {
        return escalationRepository.findByStatusOrderByEscalatedAtDesc("PENDING_FAA_REVIEW");
    }

    @Override
    public List<Escalation> getEscalationsByRequest(UUID requestId) {
        return escalationRepository.findByRequestId(requestId);
    }
}
