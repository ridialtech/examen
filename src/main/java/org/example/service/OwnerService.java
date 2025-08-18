package org.example.service;

import org.example.model.*;
import org.example.diti4_examen_java.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface OwnerService {
    
    // Portfolio Management
    List<Immeuble> getOwnerProperties(User owner);
    PortfolioSummary getPortfolioSummary(User owner);
    PropertyPerformance getPropertyPerformance(User owner, Long immeubleId);
    
    // Financial Analytics
    FinancialReport generateMonthlyReport(User owner, YearMonth month);
    FinancialReport generatePropertyReport(User owner, Long immeubleId, YearMonth month);
    List<FinancialReport> getReportsHistory(User owner, int months);
    BigDecimal getTotalRevenue(User owner, LocalDate startDate, LocalDate endDate);
    BigDecimal getTotalExpenses(User owner, LocalDate startDate, LocalDate endDate);
    Double getAverageROI(User owner);
    
    // Occupancy Analytics
    OccupancyMetrics getOccupancyMetrics(User owner);
    List<UniteLocation> getVacantUnits(User owner);
    Map<String, Object> getOccupancyTrends(User owner, int months);
    
    // Payment Analytics
    PaymentMetrics getPaymentMetrics(User owner);
    List<Paiement> getOverduePayments(User owner);
    BigDecimal getProjectedRevenue(User owner, int months);
    
    // Maintenance Management
    List<MaintenanceRequest> getMaintenanceRequests(User owner);
    List<MaintenanceRequest> getUrgentMaintenanceRequests(User owner);
    List<MaintenanceRequest> getOverdueMaintenanceRequests(User owner);
    BigDecimal getMaintenanceCosts(User owner, LocalDate startDate, LocalDate endDate);
    MaintenanceMetrics getMaintenanceMetrics(User owner);
    
    // Tenant Management
    List<Locataire> getOwnerTenants(User owner);
    TenantMetrics getTenantMetrics(User owner);
    List<Contrat> getExpiringContracts(User owner, int daysAhead);
    
    // Market Intelligence
    MarketAnalysis getMarketAnalysis(String area);
    List<PropertyRecommendation> getPropertyRecommendations(User owner);
    
    // Performance Classes
    class PortfolioSummary {
        private int totalProperties;
        private int totalUnits;
        private int occupiedUnits;
        private int vacantUnits;
        private BigDecimal totalValue;
        private BigDecimal monthlyRevenue;
        private BigDecimal annualRevenue;
        private Double averageROI;
        private Double occupancyRate;
        
        // Constructors, getters and setters
        public PortfolioSummary() {}
        
        public int getTotalProperties() { return totalProperties; }
        public void setTotalProperties(int totalProperties) { this.totalProperties = totalProperties; }
        
        public int getTotalUnits() { return totalUnits; }
        public void setTotalUnits(int totalUnits) { this.totalUnits = totalUnits; }
        
        public int getOccupiedUnits() { return occupiedUnits; }
        public void setOccupiedUnits(int occupiedUnits) { this.occupiedUnits = occupiedUnits; }
        
        public int getVacantUnits() { return vacantUnits; }
        public void setVacantUnits(int vacantUnits) { this.vacantUnits = vacantUnits; }
        
        public BigDecimal getTotalValue() { return totalValue; }
        public void setTotalValue(BigDecimal totalValue) { this.totalValue = totalValue; }
        
        public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
        public void setMonthlyRevenue(BigDecimal monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }
        
        public BigDecimal getAnnualRevenue() { return annualRevenue; }
        public void setAnnualRevenue(BigDecimal annualRevenue) { this.annualRevenue = annualRevenue; }
        
        public Double getAverageROI() { return averageROI; }
        public void setAverageROI(Double averageROI) { this.averageROI = averageROI; }
        
        public Double getOccupancyRate() { return occupancyRate; }
        public void setOccupancyRate(Double occupancyRate) { this.occupancyRate = occupancyRate; }
    }
    
    class PropertyPerformance {
        private Immeuble immeuble;
        private BigDecimal monthlyRevenue;
        private Double occupancyRate;
        private BigDecimal roi;
        private BigDecimal maintenanceCosts;
        private int vacantDays;
        private List<UniteLocation> units;
        
        public PropertyPerformance() {}
        
        public Immeuble getImmeuble() { return immeuble; }
        public void setImmeuble(Immeuble immeuble) { this.immeuble = immeuble; }
        
        public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
        public void setMonthlyRevenue(BigDecimal monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }
        
        public Double getOccupancyRate() { return occupancyRate; }
        public void setOccupancyRate(Double occupancyRate) { this.occupancyRate = occupancyRate; }
        
        public BigDecimal getRoi() { return roi; }
        public void setRoi(BigDecimal roi) { this.roi = roi; }
        
        public BigDecimal getMaintenanceCosts() { return maintenanceCosts; }
        public void setMaintenanceCosts(BigDecimal maintenanceCosts) { this.maintenanceCosts = maintenanceCosts; }
        
        public int getVacantDays() { return vacantDays; }
        public void setVacantDays(int vacantDays) { this.vacantDays = vacantDays; }
        
        public List<UniteLocation> getUnits() { return units; }
        public void setUnits(List<UniteLocation> units) { this.units = units; }
    }
    
    class OccupancyMetrics {
        private Double currentOccupancyRate;
        private Double averageOccupancyRate;
        private int totalUnits;
        private int occupiedUnits;
        private int vacantUnits;
        private Double vacancyTurnoverRate;
        private Integer averageVacancyDays;
        
        public OccupancyMetrics() {}
        
        public Double getCurrentOccupancyRate() { return currentOccupancyRate; }
        public void setCurrentOccupancyRate(Double currentOccupancyRate) { this.currentOccupancyRate = currentOccupancyRate; }
        
        public Double getAverageOccupancyRate() { return averageOccupancyRate; }
        public void setAverageOccupancyRate(Double averageOccupancyRate) { this.averageOccupancyRate = averageOccupancyRate; }
        
        public int getTotalUnits() { return totalUnits; }
        public void setTotalUnits(int totalUnits) { this.totalUnits = totalUnits; }
        
        public int getOccupiedUnits() { return occupiedUnits; }
        public void setOccupiedUnits(int occupiedUnits) { this.occupiedUnits = occupiedUnits; }
        
        public int getVacantUnits() { return vacantUnits; }
        public void setVacantUnits(int vacantUnits) { this.vacantUnits = vacantUnits; }
        
        public Double getVacancyTurnoverRate() { return vacancyTurnoverRate; }
        public void setVacancyTurnoverRate(Double vacancyTurnoverRate) { this.vacancyTurnoverRate = vacancyTurnoverRate; }
        
        public Integer getAverageVacancyDays() { return averageVacancyDays; }
        public void setAverageVacancyDays(Integer averageVacancyDays) { this.averageVacancyDays = averageVacancyDays; }
    }
    
    class PaymentMetrics {
        private BigDecimal totalCollected;
        private BigDecimal totalOutstanding;
        private Double collectionRate;
        private Integer averagePaymentDelay;
        private int overduePayments;
        private BigDecimal overdueAmount;
        
        public PaymentMetrics() {}
        
        public BigDecimal getTotalCollected() { return totalCollected; }
        public void setTotalCollected(BigDecimal totalCollected) { this.totalCollected = totalCollected; }
        
        public BigDecimal getTotalOutstanding() { return totalOutstanding; }
        public void setTotalOutstanding(BigDecimal totalOutstanding) { this.totalOutstanding = totalOutstanding; }
        
        public Double getCollectionRate() { return collectionRate; }
        public void setCollectionRate(Double collectionRate) { this.collectionRate = collectionRate; }
        
        public Integer getAveragePaymentDelay() { return averagePaymentDelay; }
        public void setAveragePaymentDelay(Integer averagePaymentDelay) { this.averagePaymentDelay = averagePaymentDelay; }
        
        public int getOverduePayments() { return overduePayments; }
        public void setOverduePayments(int overduePayments) { this.overduePayments = overduePayments; }
        
        public BigDecimal getOverdueAmount() { return overdueAmount; }
        public void setOverdueAmount(BigDecimal overdueAmount) { this.overdueAmount = overdueAmount; }
    }
    
    class MaintenanceMetrics {
        private int totalRequests;
        private int pendingRequests;
        private int overdueRequests;
        private BigDecimal totalCosts;
        private Double averageResolutionTime;
        private Map<MaintenanceRequest.MaintenanceCategory, Integer> requestsByCategory;
        
        public MaintenanceMetrics() {}
        
        public int getTotalRequests() { return totalRequests; }
        public void setTotalRequests(int totalRequests) { this.totalRequests = totalRequests; }
        
        public int getPendingRequests() { return pendingRequests; }
        public void setPendingRequests(int pendingRequests) { this.pendingRequests = pendingRequests; }
        
        public int getOverdueRequests() { return overdueRequests; }
        public void setOverdueRequests(int overdueRequests) { this.overdueRequests = overdueRequests; }
        
        public BigDecimal getTotalCosts() { return totalCosts; }
        public void setTotalCosts(BigDecimal totalCosts) { this.totalCosts = totalCosts; }
        
        public Double getAverageResolutionTime() { return averageResolutionTime; }
        public void setAverageResolutionTime(Double averageResolutionTime) { this.averageResolutionTime = averageResolutionTime; }
        
        public Map<MaintenanceRequest.MaintenanceCategory, Integer> getRequestsByCategory() { return requestsByCategory; }
        public void setRequestsByCategory(Map<MaintenanceRequest.MaintenanceCategory, Integer> requestsByCategory) { this.requestsByCategory = requestsByCategory; }
    }
    
    class TenantMetrics {
        private int totalTenants;
        private Double averageTenancyDuration;
        private Double tenantRetentionRate;
        private int newTenants;
        private int leavingTenants;
        
        public TenantMetrics() {}
        
        public int getTotalTenants() { return totalTenants; }
        public void setTotalTenants(int totalTenants) { this.totalTenants = totalTenants; }
        
        public Double getAverageTenancyDuration() { return averageTenancyDuration; }
        public void setAverageTenancyDuration(Double averageTenancyDuration) { this.averageTenancyDuration = averageTenancyDuration; }
        
        public Double getTenantRetentionRate() { return tenantRetentionRate; }
        public void setTenantRetentionRate(Double tenantRetentionRate) { this.tenantRetentionRate = tenantRetentionRate; }
        
        public int getNewTenants() { return newTenants; }
        public void setNewTenants(int newTenants) { this.newTenants = newTenants; }
        
        public int getLeavingTenants() { return leavingTenants; }
        public void setLeavingTenants(int leavingTenants) { this.leavingTenants = leavingTenants; }
    }
    
    class MarketAnalysis {
        private String area;
        private BigDecimal averageRentPerSqm;
        private Double occupancyRate;
        private Double rentGrowthRate;
        private Map<String, BigDecimal> comparativeRents;
        
        public MarketAnalysis() {}
        
        public String getArea() { return area; }
        public void setArea(String area) { this.area = area; }
        
        public BigDecimal getAverageRentPerSqm() { return averageRentPerSqm; }
        public void setAverageRentPerSqm(BigDecimal averageRentPerSqm) { this.averageRentPerSqm = averageRentPerSqm; }
        
        public Double getOccupancyRate() { return occupancyRate; }
        public void setOccupancyRate(Double occupancyRate) { this.occupancyRate = occupancyRate; }
        
        public Double getRentGrowthRate() { return rentGrowthRate; }
        public void setRentGrowthRate(Double rentGrowthRate) { this.rentGrowthRate = rentGrowthRate; }
        
        public Map<String, BigDecimal> getComparativeRents() { return comparativeRents; }
        public void setComparativeRents(Map<String, BigDecimal> comparativeRents) { this.comparativeRents = comparativeRents; }
    }
    
    class PropertyRecommendation {
        private String type;
        private String description;
        private String priority;
        private BigDecimal potentialImpact;
        
        public PropertyRecommendation() {}
        
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getPriority() { return priority; }
        public void setPriority(String priority) { this.priority = priority; }
        
        public BigDecimal getPotentialImpact() { return potentialImpact; }
        public void setPotentialImpact(BigDecimal potentialImpact) { this.potentialImpact = potentialImpact; }
    }
}