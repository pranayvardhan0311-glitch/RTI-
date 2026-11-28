package gov.rti.repository;

import gov.rti.model.Escalation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EscalationRepository extends JpaRepository<Escalation, UUID> {
    List<Escalation> findByStatusOrderByEscalatedAtDesc(String status);
    List<Escalation> findByRequestId(UUID requestId);
}
