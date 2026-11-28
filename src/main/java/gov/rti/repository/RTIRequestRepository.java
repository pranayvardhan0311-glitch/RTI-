package gov.rti.repository;

import gov.rti.model.RTIRequest;
import gov.rti.model.enums.Priority;
import gov.rti.model.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RTIRequestRepository extends JpaRepository<RTIRequest, UUID> {

    Optional<RTIRequest> findByRequestId(String requestId);

    List<RTIRequest> findByApplicantId(UUID applicantId);

    List<RTIRequest> findByDepartmentId(UUID departmentId);

    List<RTIRequest> findByAssignedOfficerId(UUID officerId);

    List<RTIRequest> findByStatus(RequestStatus status);

    List<RTIRequest> findByPriority(Priority priority);

    List<RTIRequest> findByStatusNot(RequestStatus status);

    @Query("SELECT r FROM RTIRequest r WHERE r.deadline < :now AND r.status <> 'COMPLETED' AND r.isOverdue = false")
    List<RTIRequest> findNewlyOverdueRequests(LocalDateTime now);

    @Query("SELECT r FROM RTIRequest r WHERE r.status <> 'COMPLETED'")
    List<RTIRequest> findAllActiveForQueue();

    long countByStatus(RequestStatus status);

    long countByPriority(Priority priority);

    long countByIsOverdueTrue();

    long countByIsEscalatedTrue();
}
