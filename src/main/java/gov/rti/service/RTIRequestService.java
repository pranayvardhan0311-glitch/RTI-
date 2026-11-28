package gov.rti.service;

import gov.rti.model.RTIRequest;
import gov.rti.model.User;
import gov.rti.model.enums.Priority;
import gov.rti.model.enums.RequestStatus;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service Interface: RTIRequestService
 * Demonstrates OOP Abstraction.
 */
public interface RTIRequestService {

    RTIRequest submitRequest(RTIRequest request, UUID applicantId);

    RTIRequest getRequestById(UUID id);

    RTIRequest getRequestByRequestId(String requestId);

    List<RTIRequest> getAllRequests();

    List<RTIRequest> getRequestsByApplicant(UUID applicantId);

    List<RTIRequest> getRequestsByOfficer(UUID officerId);

    List<RTIRequest> getRequestsByDepartment(UUID departmentId);

    RTIRequest assignOfficer(UUID requestId, UUID officerId, User actor);

    RTIRequest updateStatus(UUID requestId, RequestStatus newStatus, String remarks, User actor);

    RTIRequest updatePriority(UUID requestId, Priority priority, String remarks, User actor);

    RTIRequest submitOfficialReply(UUID requestId, String replySummary, String documentUrl, User actor);

    Map<String, Object> getDashboardStatistics();

    List<RTIRequest> searchRequests(String query, String status, String priority, UUID departmentId);
}
