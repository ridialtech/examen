package org.example.service.impl;

import org.example.model.*;
import org.example.diti4_examen_java.model.User;
import org.example.repository.*;
import org.example.service.OwnerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class OwnerServiceImpl implements OwnerService {

    private final ImmeubleRepository immeubleRepository;
    private final UniteLocationRepository uniteLocationRepository;
    private final ContratRepository contratRepository;
    private final PaiementRepository paiementRepository;
    private final LocataireRepository locataireRepository;
    private final MaintenanceRequestRepository maintenanceRequestRepository;
    private final FinancialReportRepository financialReportRepository;

    public OwnerServiceImpl(ImmeubleRepository immeubleRepository,
                           UniteLocationRepository uniteLocationRepository,
                           ContratRepository contratRepository,
                           PaiementRepository paiementRepository,
                           LocataireRepository locataireRepository,
                           MaintenanceRequestRepository maintenanceRequestRepository,
                           FinancialReportRepository financialReportRepository) {
        this.immeubleRepository = immeubleRepository;
        this.uniteLocationRepository = uniteLocationRepository;
        this.contratRepository = contratRepository;
        this.paiementRepository = paiementRepository;
        this.locataireRepository = locataireRepository;
        this.maintenanceRequestRepository = maintenanceRequestRepository;
        this.financialReportRepository = financialReportRepository;
    }

    @Override
    public List<Immeuble> getOwnerProperties(User owner) {
        return immeubleRepository.findByOwner(owner);
    }

    @Override
    public PortfolioSummary getPortfolioSummary(User owner) {
        List<Immeuble> properties = getOwnerProperties(owner);
        PortfolioSummary summary = new PortfolioSummary();
        
        summary.setTotalProperties(properties.size());
        
        List<UniteLocation> allUnits = properties.stream()
                .flatMap(p -> p.getUnites().stream())
                .collect(Collectors.toList());
        
        summary.setTotalUnits(allUnits.size());
        summary.setOccupiedUnits((int) allUnits.stream()
                .filter(u -> "occupe".equals(u.getStatut()))
                .count());
        summary.setVacantUnits(summary.getTotalUnits() - summary.getOccupiedUnits());
        
        if (summary.getTotalUnits() > 0) {
            summary.setOccupancyRate((double) summary.getOccupiedUnits() / summary.getTotalUnits() * 100);
        }
        
        BigDecimal totalValue = properties.stream()
                .map(p -> p.getValeurEstimee() != null ? p.getValeurEstimee() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalValue(totalValue);
        
        BigDecimal monthlyRevenue = properties.stream()
                .map(Immeuble::getRevenuMensuelTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setMonthlyRevenue(monthlyRevenue);
        summary.setAnnualRevenue(monthlyRevenue.multiply(BigDecimal.valueOf(12)));
        
        Double avgROI = properties.stream()
                .mapToDouble(p -> p.getROI().doubleValue())
                .average()
                .orElse(0.0);
        summary.setAverageROI(avgROI);
        
        return summary;
    }

    @Override
    public PropertyPerformance getPropertyPerformance(User owner, Long immeubleId) {
        Optional<Immeuble> immeubleOpt = immeubleRepository.findById(immeubleId);
        if (immeubleOpt.isEmpty() || !immeubleOpt.get().getOwner().equals(owner)) {
            return null;
        }
        
        Immeuble immeuble = immeubleOpt.get();
        PropertyPerformance performance = new PropertyPerformance();
        
        performance.setImmeuble(immeuble);
        performance.setMonthlyRevenue(immeuble.getRevenuMensuelTotal());
        performance.setOccupancyRate(immeuble.getTauxOccupation());
        performance.setRoi(immeuble.getROI());
        performance.setUnits(immeuble.getUnites());
        
        // Calculate maintenance costs for last 12 months
        LocalDate oneYearAgo = LocalDate.now().minusYears(1);
        BigDecimal maintenanceCosts = maintenanceRequestRepository
                .getTotalMaintenanceCostsByOwnerAndPeriod(owner, oneYearAgo, LocalDate.now());
        performance.setMaintenanceCosts(maintenanceCosts != null ? maintenanceCosts : BigDecimal.ZERO);
        
        return performance;
    }

    @Override
    public FinancialReport generateMonthlyReport(User owner, YearMonth month) {
        Optional<FinancialReport> existingReport = financialReportRepository
                .findByOwnerAndPeriodeAndType(owner, month, FinancialReport.ReportType.MONTHLY);
        
        if (existingReport.isPresent()) {
            return existingReport.get();
        }
        
        FinancialReport report = new FinancialReport(owner, month, FinancialReport.ReportType.MONTHLY);
        
        // Calculate revenues
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();
        
        BigDecimal rentRevenue = calculateRentRevenue(owner, startDate, endDate);
        report.setRevenuLoyers(rentRevenue);
        
        // Calculate expenses
        BigDecimal maintenanceExpenses = getMaintenanceCosts(owner, startDate, endDate);
        report.setDepensesMaintenance(maintenanceExpenses);
        
        // Set occupancy metrics
        OccupancyMetrics occupancy = getOccupancyMetrics(owner);
        report.setTauxOccupation(occupancy.getCurrentOccupancyRate());
        report.setUnitesOccupees(occupancy.getOccupiedUnits());
        report.setUnitesTotal(occupancy.getTotalUnits());
        
        return financialReportRepository.save(report);
    }

    @Override
    public FinancialReport generatePropertyReport(User owner, Long immeubleId, YearMonth month) {
        Optional<Immeuble> immeubleOpt = immeubleRepository.findById(immeubleId);
        if (immeubleOpt.isEmpty() || !immeubleOpt.get().getOwner().equals(owner)) {
            return null;
        }
        
        Immeuble immeuble = immeubleOpt.get();
        FinancialReport report = new FinancialReport(owner, month, FinancialReport.ReportType.PROPERTY_SPECIFIC);
        report.setImmeuble(immeuble);
        
        // Calculate property-specific metrics
        LocalDate startDate = month.atDay(1);
        LocalDate endDate = month.atEndOfMonth();
        
        BigDecimal propertyRevenue = immeuble.getRevenuMensuelTotal();
        report.setRevenuLoyers(propertyRevenue);
        
        // Set occupancy for this property
        report.setTauxOccupation(immeuble.getTauxOccupation());
        report.setUnitesOccupees(immeuble.getNombreUnitesOccupees());
        report.setUnitesTotal(immeuble.getUnites().size());
        
        return financialReportRepository.save(report);
    }

    @Override
    public List<FinancialReport> getReportsHistory(User owner, int months) {
        YearMonth startPeriod = YearMonth.now().minusMonths(months);
        YearMonth endPeriod = YearMonth.now();
        return financialReportRepository.findByOwnerAndPeriodRange(owner, startPeriod, endPeriod);
    }

    @Override
    public BigDecimal getTotalRevenue(User owner, LocalDate startDate, LocalDate endDate) {
        return calculateRentRevenue(owner, startDate, endDate);
    }

    @Override
    public BigDecimal getTotalExpenses(User owner, LocalDate startDate, LocalDate endDate) {
        return getMaintenanceCosts(owner, startDate, endDate);
    }

    @Override
    public Double getAverageROI(User owner) {
        YearMonth oneYearAgo = YearMonth.now().minusYears(1);
        return financialReportRepository.getAverageROIByOwnerSince(owner, oneYearAgo);
    }

    @Override
    public OccupancyMetrics getOccupancyMetrics(User owner) {
        List<Immeuble> properties = getOwnerProperties(owner);
        List<UniteLocation> allUnits = properties.stream()
                .flatMap(p -> p.getUnites().stream())
                .collect(Collectors.toList());
        
        OccupancyMetrics metrics = new OccupancyMetrics();
        metrics.setTotalUnits(allUnits.size());
        metrics.setOccupiedUnits((int) allUnits.stream()
                .filter(u -> "occupe".equals(u.getStatut()))
                .count());
        metrics.setVacantUnits(metrics.getTotalUnits() - metrics.getOccupiedUnits());
        
        if (metrics.getTotalUnits() > 0) {
            metrics.setCurrentOccupancyRate((double) metrics.getOccupiedUnits() / metrics.getTotalUnits() * 100);
        }
        
        return metrics;
    }

    @Override
    public List<UniteLocation> getVacantUnits(User owner) {
        List<Immeuble> properties = getOwnerProperties(owner);
        return properties.stream()
                .flatMap(p -> p.getUnites().stream())
                .filter(u -> "disponible".equals(u.getStatut()))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getOccupancyTrends(User owner, int months) {
        Map<String, Object> trends = new HashMap<>();
        List<FinancialReport> reports = getReportsHistory(owner, months);
        
        List<Double> occupancyRates = reports.stream()
                .map(FinancialReport::getTauxOccupation)
                .collect(Collectors.toList());
        
        trends.put("occupancyRates", occupancyRates);
        trends.put("periods", reports.stream()
                .map(r -> r.getPeriode().toString())
                .collect(Collectors.toList()));
        
        return trends;
    }

    @Override
    public PaymentMetrics getPaymentMetrics(User owner) {
        List<Immeuble> properties = getOwnerProperties(owner);
        List<Contrat> contracts = properties.stream()
                .flatMap(p -> p.getUnites().stream())
                .map(u -> contratRepository.findActiveContractByUnite(u.getId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
        
        List<Paiement> allPayments = contracts.stream()
                .flatMap(c -> c.getPaiements().stream())
                .collect(Collectors.toList());
        
        PaymentMetrics metrics = new PaymentMetrics();
        
        BigDecimal totalCollected = allPayments.stream()
                .filter(p -> "paye".equals(p.getStatut()))
                .map(p -> BigDecimal.valueOf(p.getMontant()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setTotalCollected(totalCollected);
        
        BigDecimal totalOutstanding = allPayments.stream()
                .filter(p -> "en_retard".equals(p.getStatut()) || "en_attente".equals(p.getStatut()))
                .map(p -> BigDecimal.valueOf(p.getMontant()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setTotalOutstanding(totalOutstanding);
        
        long overdueCount = allPayments.stream()
                .filter(p -> "en_retard".equals(p.getStatut()))
                .count();
        metrics.setOverduePayments((int) overdueCount);
        
        return metrics;
    }

    @Override
    public List<Paiement> getOverduePayments(User owner) {
        List<Immeuble> properties = getOwnerProperties(owner);
        return properties.stream()
                .flatMap(p -> p.getUnites().stream())
                .map(u -> contratRepository.findActiveContractByUnite(u.getId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .flatMap(c -> c.getPaiements().stream())
                .filter(p -> "en_retard".equals(p.getStatut()))
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal getProjectedRevenue(User owner, int months) {
        BigDecimal monthlyRevenue = getPortfolioSummary(owner).getMonthlyRevenue();
        return monthlyRevenue.multiply(BigDecimal.valueOf(months));
    }

    @Override
    public List<MaintenanceRequest> getMaintenanceRequests(User owner) {
        return maintenanceRequestRepository.findByOwner(owner);
    }

    @Override
    public List<MaintenanceRequest> getUrgentMaintenanceRequests(User owner) {
        return maintenanceRequestRepository.findByOwnerAndPriorite(owner, MaintenanceRequest.MaintenancePriority.URGENT);
    }

    @Override
    public List<MaintenanceRequest> getOverdueMaintenanceRequests(User owner) {
        return maintenanceRequestRepository.findOverdueRequests(
                LocalDate.now(),
                Arrays.asList(MaintenanceRequest.MaintenanceStatus.COMPLETED, MaintenanceRequest.MaintenanceStatus.CANCELLED)
        ).stream()
        .filter(mr -> mr.getImmeuble().getOwner().equals(owner))
        .collect(Collectors.toList());
    }

    @Override
    public BigDecimal getMaintenanceCosts(User owner, LocalDate startDate, LocalDate endDate) {
        BigDecimal costs = maintenanceRequestRepository.getTotalMaintenanceCostsByOwnerAndPeriod(owner, startDate, endDate);
        return costs != null ? costs : BigDecimal.ZERO;
    }

    @Override
    public MaintenanceMetrics getMaintenanceMetrics(User owner) {
        List<MaintenanceRequest> requests = getMaintenanceRequests(owner);
        MaintenanceMetrics metrics = new MaintenanceMetrics();
        
        metrics.setTotalRequests(requests.size());
        metrics.setPendingRequests((int) requests.stream()
                .filter(r -> r.getStatut() == MaintenanceRequest.MaintenanceStatus.PENDING)
                .count());
        metrics.setOverdueRequests(getOverdueMaintenanceRequests(owner).size());
        
        BigDecimal totalCosts = requests.stream()
                .filter(r -> r.getCoutReel() != null)
                .map(MaintenanceRequest::getCoutReel)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        metrics.setTotalCosts(totalCosts);
        
        return metrics;
    }

    @Override
    public List<Locataire> getOwnerTenants(User owner) {
        List<Immeuble> properties = getOwnerProperties(owner);
        return properties.stream()
                .flatMap(p -> p.getUnites().stream())
                .map(u -> contratRepository.findActiveContractByUnite(u.getId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(Contrat::getLocataire)
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public TenantMetrics getTenantMetrics(User owner) {
        List<Locataire> tenants = getOwnerTenants(owner);
        TenantMetrics metrics = new TenantMetrics();
        
        metrics.setTotalTenants(tenants.size());
        
        // Calculate average tenancy duration and other metrics
        List<Contrat> allContracts = getOwnerProperties(owner).stream()
                .flatMap(p -> p.getUnites().stream())
                .map(u -> contratRepository.findByUniteLocation(u))
                .flatMap(List::stream)
                .collect(Collectors.toList());
        
        double avgDuration = allContracts.stream()
                .filter(c -> c.getDateFin().isBefore(LocalDate.now()))
                .mapToLong(c -> ChronoUnit.DAYS.between(c.getDateDebut(), c.getDateFin()))
                .average()
                .orElse(0.0);
        
        metrics.setAverageTenancyDuration(avgDuration / 365.0); // Convert to years
        
        return metrics;
    }

    @Override
    public List<Contrat> getExpiringContracts(User owner, int daysAhead) {
        LocalDate deadline = LocalDate.now().plusDays(daysAhead);
        List<Immeuble> properties = getOwnerProperties(owner);
        
        return properties.stream()
                .flatMap(p -> p.getUnites().stream())
                .map(u -> contratRepository.findActiveContractByUnite(u.getId()))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .filter(c -> c.getDateFin().isBefore(deadline))
                .collect(Collectors.toList());
    }

    @Override
    public MarketAnalysis getMarketAnalysis(String area) {
        // This would typically integrate with external market data APIs
        MarketAnalysis analysis = new MarketAnalysis();
        analysis.setArea(area);
        analysis.setAverageRentPerSqm(BigDecimal.valueOf(15000)); // Example data
        analysis.setOccupancyRate(85.0);
        analysis.setRentGrowthRate(5.2);
        
        Map<String, BigDecimal> comparativeRents = new HashMap<>();
        comparativeRents.put("Plateau", BigDecimal.valueOf(18000));
        comparativeRents.put("Almadies", BigDecimal.valueOf(22000));
        comparativeRents.put("Mermoz", BigDecimal.valueOf(16000));
        analysis.setComparativeRents(comparativeRents);
        
        return analysis;
    }

    @Override
    public List<PropertyRecommendation> getPropertyRecommendations(User owner) {
        List<PropertyRecommendation> recommendations = new ArrayList<>();
        
        // Analyze portfolio and generate recommendations
        PortfolioSummary summary = getPortfolioSummary(owner);
        
        if (summary.getOccupancyRate() < 90) {
            PropertyRecommendation rec = new PropertyRecommendation();
            rec.setType("OCCUPANCY_IMPROVEMENT");
            rec.setDescription("Améliorer le taux d'occupation en révisant les prix ou en améliorant le marketing");
            rec.setPriority("HIGH");
            rec.setPotentialImpact(BigDecimal.valueOf(50000));
            recommendations.add(rec);
        }
        
        if (summary.getAverageROI() < 6.0) {
            PropertyRecommendation rec = new PropertyRecommendation();
            rec.setType("ROI_OPTIMIZATION");
            rec.setDescription("Optimiser le retour sur investissement en augmentant les loyers ou réduisant les coûts");
            rec.setPriority("MEDIUM");
            rec.setPotentialImpact(BigDecimal.valueOf(30000));
            recommendations.add(rec);
        }
        
        return recommendations;
    }

    // Helper methods
    private BigDecimal calculateRentRevenue(User owner, LocalDate startDate, LocalDate endDate) {
        List<Immeuble> properties = getOwnerProperties(owner);
        return properties.stream()
                .flatMap(p -> p.getUnites().stream())
                .filter(u -> "occupe".equals(u.getStatut()))
                .map(u -> BigDecimal.valueOf(u.getLoyer()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}