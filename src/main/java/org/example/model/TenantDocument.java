package org.example.model;

import jakarta.persistence.*;
import org.example.diti4_examen_java.model.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "tenant_documents")
public class TenantDocument {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "locataire_id", nullable = false)
    private Locataire locataire;

    @ManyToOne
    @JoinColumn(name = "contrat_id")
    private Contrat contrat;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DocumentType type;

    @Column(nullable = false)
    private String filePath;

    private String description;
    
    private Long fileSize;
    private String mimeType;

    @ManyToOne
    @JoinColumn(name = "uploaded_by_id")
    private User uploadedBy;

    private LocalDateTime uploadedAt;
    private LocalDateTime expirationDate;

    @Column(nullable = false)
    private boolean isActive = true;

    // Default constructor
    public TenantDocument() {
        this.uploadedAt = LocalDateTime.now();
    }

    // Enums
    public enum DocumentType {
        LEASE_AGREEMENT,
        INSURANCE_POLICY,
        PAYMENT_RECEIPT,
        INVENTORY_CHECKLIST,
        IDENTIFICATION,
        INCOME_PROOF,
        BANK_STATEMENT,
        MAINTENANCE_INVOICE,
        UTILITY_BILL,
        OTHER
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Locataire getLocataire() {
        return locataire;
    }

    public void setLocataire(Locataire locataire) {
        this.locataire = locataire;
    }

    public Contrat getContrat() {
        return contrat;
    }

    public void setContrat(Contrat contrat) {
        this.contrat = contrat;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DocumentType getType() {
        return type;
    }

    public void setType(DocumentType type) {
        this.type = type;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getFileSize() {
        return fileSize;
    }

    public void setFileSize(Long fileSize) {
        this.fileSize = fileSize;
    }

    public String getMimeType() {
        return mimeType;
    }

    public void setMimeType(String mimeType) {
        this.mimeType = mimeType;
    }

    public User getUploadedBy() {
        return uploadedBy;
    }

    public void setUploadedBy(User uploadedBy) {
        this.uploadedBy = uploadedBy;
    }

    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }

    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }

    public LocalDateTime getExpirationDate() {
        return expirationDate;
    }

    public void setExpirationDate(LocalDateTime expirationDate) {
        this.expirationDate = expirationDate;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    // Utility methods
    public boolean isExpired() {
        return expirationDate != null && expirationDate.isBefore(LocalDateTime.now());
    }

    public boolean isExpiringWithin(int days) {
        return expirationDate != null && 
               expirationDate.isBefore(LocalDateTime.now().plusDays(days));
    }

    public String getFormattedFileSize() {
        if (fileSize == null) return "Unknown";
        
        double kb = fileSize / 1024.0;
        if (kb < 1024) return String.format("%.1f KB", kb);
        
        double mb = kb / 1024.0;
        if (mb < 1024) return String.format("%.1f MB", mb);
        
        double gb = mb / 1024.0;
        return String.format("%.1f GB", gb);
    }
}