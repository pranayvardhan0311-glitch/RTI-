package gov.rti.controller;

import gov.rti.model.Document;
import gov.rti.model.RTIRequest;
import gov.rti.model.User;
import gov.rti.repository.DocumentRepository;
import gov.rti.repository.RTIRequestRepository;
import gov.rti.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private RTIRequestRepository requestRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/request/{requestId}")
    public ResponseEntity<List<Document>> getByRequest(@PathVariable UUID requestId) {
        return ResponseEntity.ok(documentRepository.findByRequestIdOrderByCreatedAtDesc(requestId));
    }

    @PostMapping
    public ResponseEntity<?> uploadDocument(@RequestBody Map<String, Object> payload) {
        UUID requestId = UUID.fromString((String) payload.get("requestId"));
        UUID userId = payload.get("uploadedBy") != null ? UUID.fromString((String) payload.get("uploadedBy")) : null;

        RTIRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("RTI Request not found"));
        User user = userId != null ? userRepository.findById(userId).orElse(null) : null;

        String fileName = (String) payload.getOrDefault("fileName", "supporting_attachment.pdf");
        String fileType = (String) payload.getOrDefault("fileType", "application/pdf");
        String fileUrl = (String) payload.getOrDefault("fileUrl", "/uploads/" + fileName);
        String docType = (String) payload.getOrDefault("documentType", "SUPPORTING_DOC");
        String remarks = (String) payload.get("remarks");

        Document doc = new Document(request, user, fileName, fileType, 512000L, fileUrl, docType, remarks);
        Document saved = documentRepository.save(doc);

        return ResponseEntity.ok(saved);
    }
}
