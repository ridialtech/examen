package org.example.model;

import jakarta.persistence.*;
import org.example.diti4_examen_java.model.User;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
public class Immeuble {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 255)
    private String nom;
    
    @Column(length = 500)
    private String adresse;
    
    @Column(length = 1000)
    private String description;
    
    // Owner relationship
    @ManyToOne
    @JoinColumn(name = "owner_id")
    private User owner;
    
    // Financial tracking fields
    private BigDecimal prixAchat;
    private LocalDate dateAchat;
    private BigDecimal valeurEstimee;
    private LocalDate dateDerniereEvaluation;
    private BigDecimal coutsMaintenance;
    private BigDecimal chargesAnnuelles;
    private String typeImmeuble; // APPARTEMENT, MAISON, COMMERCIAL, etc.
    private Integer anneConstruction;
    private Double surfaceTotale;
    
    // Property management fields
    private String statutGestion; // ACTIF, MAINTENANCE, VENDU
    private String notes;

    @ElementCollection
    private List<String> equipements;

    @OneToMany(mappedBy = "immeuble", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UniteLocation> unites;

    // Constructors
    public Immeuble() {}

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getEquipements() {
        return equipements;
    }

    public void setEquipements(List<String> equipements) {
        this.equipements = equipements;
    }

    public List<UniteLocation> getUnites() {
        return unites;
    }

    public void setUnites(List<UniteLocation> unites) {
        this.unites = unites;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public BigDecimal getPrixAchat() {
        return prixAchat;
    }

    public void setPrixAchat(BigDecimal prixAchat) {
        this.prixAchat = prixAchat;
    }

    public LocalDate getDateAchat() {
        return dateAchat;
    }

    public void setDateAchat(LocalDate dateAchat) {
        this.dateAchat = dateAchat;
    }

    public BigDecimal getValeurEstimee() {
        return valeurEstimee;
    }

    public void setValeurEstimee(BigDecimal valeurEstimee) {
        this.valeurEstimee = valeurEstimee;
    }

    public LocalDate getDateDerniereEvaluation() {
        return dateDerniereEvaluation;
    }

    public void setDateDerniereEvaluation(LocalDate dateDerniereEvaluation) {
        this.dateDerniereEvaluation = dateDerniereEvaluation;
    }

    public BigDecimal getCoutsMaintenance() {
        return coutsMaintenance;
    }

    public void setCoutsMaintenance(BigDecimal coutsMaintenance) {
        this.coutsMaintenance = coutsMaintenance;
    }

    public BigDecimal getChargesAnnuelles() {
        return chargesAnnuelles;
    }

    public void setChargesAnnuelles(BigDecimal chargesAnnuelles) {
        this.chargesAnnuelles = chargesAnnuelles;
    }

    public String getTypeImmeuble() {
        return typeImmeuble;
    }

    public void setTypeImmeuble(String typeImmeuble) {
        this.typeImmeuble = typeImmeuble;
    }

    public Integer getAnneConstruction() {
        return anneConstruction;
    }

    public void setAnneConstruction(Integer anneConstruction) {
        this.anneConstruction = anneConstruction;
    }

    public Double getSurfaceTotale() {
        return surfaceTotale;
    }

    public void setSurfaceTotale(Double surfaceTotale) {
        this.surfaceTotale = surfaceTotale;
    }

    public String getStatutGestion() {
        return statutGestion;
    }

    public void setStatutGestion(String statutGestion) {
        this.statutGestion = statutGestion;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Utility methods for property owners
    public BigDecimal getROI() {
        if (prixAchat == null || prixAchat.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        
        BigDecimal revenuMensuel = getRevenuMensuelTotal();
        BigDecimal revenuAnnuel = revenuMensuel.multiply(BigDecimal.valueOf(12));
        
        return revenuAnnuel.divide(prixAchat, 4, java.math.RoundingMode.HALF_UP)
                          .multiply(BigDecimal.valueOf(100));
    }
    
    public BigDecimal getRevenuMensuelTotal() {
        if (unites == null) return BigDecimal.ZERO;
        
        return unites.stream()
                .filter(unite -> "occupe".equals(unite.getStatut()))
                .map(unite -> BigDecimal.valueOf(unite.getLoyer()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
    
    public int getNombreUnitesOccupees() {
        if (unites == null) return 0;
        return (int) unites.stream()
                .filter(unite -> "occupe".equals(unite.getStatut()))
                .count();
    }
    
    public int getNombreUnitesDisponibles() {
        if (unites == null) return 0;
        return (int) unites.stream()
                .filter(unite -> "disponible".equals(unite.getStatut()))
                .count();
    }
    
    public double getTauxOccupation() {
        if (unites == null || unites.isEmpty()) return 0;
        return (double) getNombreUnitesOccupees() / unites.size() * 100;
    }
}
