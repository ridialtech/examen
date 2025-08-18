package org.example.model;

import jakarta.persistence.*;
import org.example.diti4_examen_java.model.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "maintenance_requests")
public class MaintenanceRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "immeuble_id", nullable = false)
    private Immeuble immeuble;

    @ManyToOne
    @JoinColumn(name = "unite_id")
    private UniteLocation uniteLocation;

    @ManyToOne
    @JoinColumn(name = "requested_by_id")
    private User requestedBy; // Locataire ou propriétaire

    @Column(nullable = false)
    private String titre;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MaintenancePriority priorite = MaintenancePriority.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MaintenanceStatus statut = MaintenanceStatus.PENDING;

    @Enumerated(EnumType.STRING)
    private MaintenanceCategory categorie;

    private LocalDateTime dateCreation;
    private LocalDate dateScheduled;
    private LocalDate dateCompleted;

    private String vendorName;
    private String vendorContact;
    private BigDecimal coutEstime;
    private BigDecimal coutReel;

    @Column(length = 1000)
    private String notes;

    @Column(length = 1000)
    private String resolutionNotes;

    // Photos/documents
    @ElementCollection
    private java.util.List<String> photosUrls;

    // Default constructor
    public MaintenanceRequest() {
        this.dateCreation = LocalDateTime.now();
    }

    // Enums
    public enum MaintenancePriority {
        LOW, MEDIUM, HIGH, URGENT
    }

    public enum MaintenanceStatus {
        PENDING, SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED
    }

    public enum MaintenanceCategory {
        PLUMBING, ELECTRICAL, HVAC, APPLIANCES, PAINTING, FLOORING, 
        ROOFING, WINDOWS, DOORS, GENERAL_REPAIR, LANDSCAPING, SECURITY
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Immeuble getImmeuble() {
        return immeuble;
    }

    public void setImmeuble(Immeuble immeuble) {
        this.immeuble = immeuble;
    }

    public UniteLocation getUniteLocation() {
        return uniteLocation;
    }

    public void setUniteLocation(UniteLocation uniteLocation) {
        this.uniteLocation = uniteLocation;
    }

    public User getRequestedBy() {
        return requestedBy;
    }

    public void setRequestedBy(User requestedBy) {
        this.requestedBy = requestedBy;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public MaintenancePriority getPriorite() {
        return priorite;
    }

    public void setPriorite(MaintenancePriority priorite) {
        this.priorite = priorite;
    }

    public MaintenanceStatus getStatut() {
        return statut;
    }

    public void setStatut(MaintenanceStatus statut) {
        this.statut = statut;
    }

    public MaintenanceCategory getCategorie() {
        return categorie;
    }

    public void setCategorie(MaintenanceCategory categorie) {
        this.categorie = categorie;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDate getDateScheduled() {
        return dateScheduled;
    }

    public void setDateScheduled(LocalDate dateScheduled) {
        this.dateScheduled = dateScheduled;
    }

    public LocalDate getDateCompleted() {
        return dateCompleted;
    }

    public void setDateCompleted(LocalDate dateCompleted) {
        this.dateCompleted = dateCompleted;
    }

    public String getVendorName() {
        return vendorName;
    }

    public void setVendorName(String vendorName) {
        this.vendorName = vendorName;
    }

    public String getVendorContact() {
        return vendorContact;
    }

    public void setVendorContact(String vendorContact) {
        this.vendorContact = vendorContact;
    }

    public BigDecimal getCoutEstime() {
        return coutEstime;
    }

    public void setCoutEstime(BigDecimal coutEstime) {
        this.coutEstime = coutEstime;
    }

    public BigDecimal getCoutReel() {
        return coutReel;
    }

    public void setCoutReel(BigDecimal coutReel) {
        this.coutReel = coutReel;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public String getResolutionNotes() {
        return resolutionNotes;
    }

    public void setResolutionNotes(String resolutionNotes) {
        this.resolutionNotes = resolutionNotes;
    }

    public java.util.List<String> getPhotosUrls() {
        return photosUrls;
    }

    public void setPhotosUrls(java.util.List<String> photosUrls) {
        this.photosUrls = photosUrls;
    }

    // Utility methods
    public boolean isOverdue() {
        if (dateScheduled == null || statut == MaintenanceStatus.COMPLETED || statut == MaintenanceStatus.CANCELLED) {
            return false;
        }
        return dateScheduled.isBefore(LocalDate.now());
    }

    public boolean isUrgent() {
        return priorite == MaintenancePriority.URGENT;
    }

    public long getDaysOpen() {
        if (statut == MaintenanceStatus.COMPLETED || statut == MaintenanceStatus.CANCELLED) {
            LocalDate endDate = dateCompleted != null ? dateCompleted : LocalDate.now();
            return java.time.temporal.ChronoUnit.DAYS.between(dateCreation.toLocalDate(), endDate);
        }
        return java.time.temporal.ChronoUnit.DAYS.between(dateCreation.toLocalDate(), LocalDate.now());
    }
}