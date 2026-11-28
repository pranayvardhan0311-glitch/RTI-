package gov.rti.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Document Entity
 * Stores metadata and file references for supporting citizen docs and official CPIO replies.
 */
@Entity
@Table(name = "documents")
@Getter
@Setter
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "request_id", nullable = false)
    @JsonIgnore
    private RTIRequest request;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploaded_by")
    @JsonIgnore
    private User uploadedBy;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(name = "file_url", nullable = false, columnDefinition = "TEXT")
    private String fileUrl;

    @Column(name = "document_type", nullable = false)
    private String documentType = "SUPPORTING_DOC"; // SUPPORTING_DOC or OFFICIAL_REPLY

    @Column(columnDefinition = "TEXT")
    private String remarks;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    public Document() {
    }

    public Document(RTIRequest request, User uploadedBy, String fileName, String fileType,
                    Long fileSizeBytes, String fileUrl, String documentType, String remarks) {
        this.request = request;
        this.uploadedBy = uploadedBy;
        this.fileName = fileName;
        this.fileType = fileType;
        this.fileSizeBytes = fileSizeBytes;
        this.fileUrl = fileUrl;
        this.documentType = documentType;
        this.remarks = remarks;
        this.createdAt = LocalDateTime.now();
    }
}
