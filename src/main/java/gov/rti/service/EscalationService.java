package gov.rti.service;

import gov.rti.model.Escalation;
import gov.rti.model.RTIRequest;
import gov.rti.model.User;

import java.util.List;
import java.util.UUID;

/**
 * Service Interface: EscalationService
 * Manages appeals and statutory escalations to the First Appellate Authority (FAA).
 */
public interface EscalationService {

    Escalation escalateOverdueRequest(RTIRequest request, String reason);

    Escalation fileApplicantAppeal(UUID requestId, UUID applicantId, String appealReason);

    Escalation resolveEscalation(UUID escalationId, String resolutionRemarks, User officer);

    List<Escalation> getPendingEscalations();

    List<Escalation> getEscalationsByRequest(UUID requestId);
}
