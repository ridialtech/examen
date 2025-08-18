package org.example.model;

import jakarta.persistence.*;
import org.example.diti4_examen_java.model.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

@Entity
@Table(name = "financial_reports")
public class FinancialReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne
    @JoinColumn(name = "immeuble_id")
    private Immeuble immeuble; // Null pour rapport global

    @Column(nullable = false)
    private YearMonth periode; // Année-mois du rapport

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ReportType type;

    // Revenus
    private BigDecimal revenuLoyers = BigDecimal.ZERO;
    private BigDecimal revenuAutres = BigDecimal.ZERO; // Parking, services, etc.
    private BigDecimal revenuTotal = BigDecimal.ZERO;

    // Dépenses
    private BigDecimal depensesMaintenance = BigDecimal.ZERO;
    private BigDecimal depensesCharges = BigDecimal.ZERO;
    private BigDecimal depensesAssurance = BigDecimal.ZERO;
    private BigDecimal depensesTaxes = BigDecimal.ZERO;
    private BigDecimal depensesGestion = BigDecimal.ZERO;
    private BigDecimal depensesAutres = BigDecimal.ZERO;
    private BigDecimal depensesTotal = BigDecimal.ZERO;

    // Résultats
    private BigDecimal beneficeNet = BigDecimal.ZERO;
    private BigDecimal cashFlow = BigDecimal.ZERO;
    private BigDecimal roi = BigDecimal.ZERO; // Return on Investment %

    // Métriques d'occupation
    private Double tauxOccupation = 0.0;
    private Integer unitesOccupees = 0;
    private Integer unitesTotal = 0;

    // Métriques de paiement
    private BigDecimal paiementsRecus = BigDecimal.ZERO;
    private BigDecimal paiementsEnRetard = BigDecimal.ZERO;
    private Integer joursRetardMoyen = 0;

    private LocalDate dateGeneration;
    private String notes;

    public enum ReportType {
        MONTHLY, QUARTERLY, ANNUAL, PROPERTY_SPECIFIC
    }

    // Default constructor
    public FinancialReport() {
        this.dateGeneration = LocalDate.now();
    }

    // Constructor for specific period
    public FinancialReport(User owner, YearMonth periode, ReportType type) {
        this();
        this.owner = owner;
        this.periode = periode;
        this.type = type;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public Immeuble getImmeuble() {
        return immeuble;
    }

    public void setImmeuble(Immeuble immeuble) {
        this.immeuble = immeuble;
    }

    public YearMonth getPeriode() {
        return periode;
    }

    public void setPeriode(YearMonth periode) {
        this.periode = periode;
    }

    public ReportType getType() {
        return type;
    }

    public void setType(ReportType type) {
        this.type = type;
    }

    public BigDecimal getRevenuLoyers() {
        return revenuLoyers;
    }

    public void setRevenuLoyers(BigDecimal revenuLoyers) {
        this.revenuLoyers = revenuLoyers;
        calculateTotals();
    }

    public BigDecimal getRevenuAutres() {
        return revenuAutres;
    }

    public void setRevenuAutres(BigDecimal revenuAutres) {
        this.revenuAutres = revenuAutres;
        calculateTotals();
    }

    public BigDecimal getRevenuTotal() {
        return revenuTotal;
    }

    public void setRevenuTotal(BigDecimal revenuTotal) {
        this.revenuTotal = revenuTotal;
    }

    public BigDecimal getDepensesMaintenance() {
        return depensesMaintenance;
    }

    public void setDepensesMaintenance(BigDecimal depensesMaintenance) {
        this.depensesMaintenance = depensesMaintenance;
        calculateTotals();
    }

    public BigDecimal getDepensesCharges() {
        return depensesCharges;
    }

    public void setDepensesCharges(BigDecimal depensesCharges) {
        this.depensesCharges = depensesCharges;
        calculateTotals();
    }

    public BigDecimal getDepensesAssurance() {
        return depensesAssurance;
    }

    public void setDepensesAssurance(BigDecimal depensesAssurance) {
        this.depensesAssurance = depensesAssurance;
        calculateTotals();
    }

    public BigDecimal getDepensesTaxes() {
        return depensesTaxes;
    }

    public void setDepensesTaxes(BigDecimal depensesTaxes) {
        this.depensesTaxes = depensesTaxes;
        calculateTotals();
    }

    public BigDecimal getDepensesGestion() {
        return depensesGestion;
    }

    public void setDepensesGestion(BigDecimal depensesGestion) {
        this.depensesGestion = depensesGestion;
        calculateTotals();
    }

    public BigDecimal getDepensesAutres() {
        return depensesAutres;
    }

    public void setDepensesAutres(BigDecimal depensesAutres) {
        this.depensesAutres = depensesAutres;
        calculateTotals();
    }

    public BigDecimal getDepensesTotal() {
        return depensesTotal;
    }

    public void setDepensesTotal(BigDecimal depensesTotal) {
        this.depensesTotal = depensesTotal;
    }

    public BigDecimal getBeneficeNet() {
        return beneficeNet;
    }

    public void setBeneficeNet(BigDecimal beneficeNet) {
        this.beneficeNet = beneficeNet;
    }

    public BigDecimal getCashFlow() {
        return cashFlow;
    }

    public void setCashFlow(BigDecimal cashFlow) {
        this.cashFlow = cashFlow;
    }

    public BigDecimal getRoi() {
        return roi;
    }

    public void setRoi(BigDecimal roi) {
        this.roi = roi;
    }

    public Double getTauxOccupation() {
        return tauxOccupation;
    }

    public void setTauxOccupation(Double tauxOccupation) {
        this.tauxOccupation = tauxOccupation;
    }

    public Integer getUnitesOccupees() {
        return unitesOccupees;
    }

    public void setUnitesOccupees(Integer unitesOccupees) {
        this.unitesOccupees = unitesOccupees;
    }

    public Integer getUnitesTotal() {
        return unitesTotal;
    }

    public void setUnitesTotal(Integer unitesTotal) {
        this.unitesTotal = unitesTotal;
    }

    public BigDecimal getPaiementsRecus() {
        return paiementsRecus;
    }

    public void setPaiementsRecus(BigDecimal paiementsRecus) {
        this.paiementsRecus = paiementsRecus;
    }

    public BigDecimal getPaiementsEnRetard() {
        return paiementsEnRetard;
    }

    public void setPaiementsEnRetard(BigDecimal paiementsEnRetard) {
        this.paiementsEnRetard = paiementsEnRetard;
    }

    public Integer getJoursRetardMoyen() {
        return joursRetardMoyen;
    }

    public void setJoursRetardMoyen(Integer joursRetardMoyen) {
        this.joursRetardMoyen = joursRetardMoyen;
    }

    public LocalDate getDateGeneration() {
        return dateGeneration;
    }

    public void setDateGeneration(LocalDate dateGeneration) {
        this.dateGeneration = dateGeneration;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    // Utility methods
    private void calculateTotals() {
        this.revenuTotal = (revenuLoyers != null ? revenuLoyers : BigDecimal.ZERO)
                .add(revenuAutres != null ? revenuAutres : BigDecimal.ZERO);

        this.depensesTotal = (depensesMaintenance != null ? depensesMaintenance : BigDecimal.ZERO)
                .add(depensesCharges != null ? depensesCharges : BigDecimal.ZERO)
                .add(depensesAssurance != null ? depensesAssurance : BigDecimal.ZERO)
                .add(depensesTaxes != null ? depensesTaxes : BigDecimal.ZERO)
                .add(depensesGestion != null ? depensesGestion : BigDecimal.ZERO)
                .add(depensesAutres != null ? depensesAutres : BigDecimal.ZERO);

        this.beneficeNet = revenuTotal.subtract(depensesTotal);
        this.cashFlow = beneficeNet; // Simplified - could include depreciation, etc.
    }

    public BigDecimal getMarginBeneficiaire() {
        if (revenuTotal.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return beneficeNet.divide(revenuTotal, 4, java.math.RoundingMode.HALF_UP)
                         .multiply(BigDecimal.valueOf(100));
    }

    public boolean isProfitable() {
        return beneficeNet.compareTo(BigDecimal.ZERO) > 0;
    }
}