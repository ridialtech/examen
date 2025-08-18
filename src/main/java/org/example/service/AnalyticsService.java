package org.example.service;

import org.example.diti4_examen_java.model.Role;
import org.example.diti4_examen_java.repository.UserRepository;
import org.example.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ContratService contratService;
    
    @Autowired
    private PaiementService paiementService;
    
    @Autowired
    private ImmeubleService immeubleService;
    
    @Autowired
    private UniteLocationService uniteLocationService;
    
    @Autowired
    private LocataireService locataireService;

    // ======================= REVENUE ANALYTICS =======================

    public Map<String, Object> getRevenueAnalytics(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> analytics = new HashMap<>();
        
        List<Paiement> allPayments = paiementService.findAll();
        List<Paiement> filteredPayments = allPayments.stream()
            .filter(p -> p.getDatePaiement() != null &&
                        (startDate == null || !p.getDatePaiement().isBefore(startDate)) &&
                        (endDate == null || !p.getDatePaiement().isAfter(endDate)))
            .collect(Collectors.toList());

        // Total revenues
        double totalRevenue = filteredPayments.stream()
            .filter(p -> "paye".equals(p.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();

        double pendingRevenue = filteredPayments.stream()
            .filter(p -> "en_attente".equals(p.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();

        double overdueRevenue = filteredPayments.stream()
            .filter(p -> "en_retard".equals(p.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();

        analytics.put("totalRevenue", totalRevenue);
        analytics.put("pendingRevenue", pendingRevenue);
        analytics.put("overdueRevenue", overdueRevenue);
        analytics.put("totalPossibleRevenue", totalRevenue + pendingRevenue + overdueRevenue);

        // Revenue growth calculation
        if (startDate != null && endDate != null) {
            LocalDate previousStartDate = startDate.minus(ChronoUnit.DAYS.between(startDate, endDate), ChronoUnit.DAYS);
            LocalDate previousEndDate = startDate.minusDays(1);
            
            double previousRevenue = allPayments.stream()
                .filter(p -> p.getDatePaiement() != null &&
                           !p.getDatePaiement().isBefore(previousStartDate) &&
                           !p.getDatePaiement().isAfter(previousEndDate) &&
                           "paye".equals(p.getStatut()))
                .mapToDouble(Paiement::getMontant)
                .sum();

            double growthRate = previousRevenue > 0 ? ((totalRevenue - previousRevenue) / previousRevenue) * 100 : 0;
            analytics.put("revenueGrowthRate", growthRate);
            analytics.put("previousPeriodRevenue", previousRevenue);
        }

        // Monthly revenue breakdown
        analytics.put("monthlyBreakdown", getMonthlyRevenueBreakdown(filteredPayments));

        return analytics;
    }

    public List<Map<String, Object>> getMonthlyRevenueBreakdown(List<Paiement> payments) {
        Map<YearMonth, Double> monthlyRevenue = payments.stream()
            .filter(p -> p.getDatePaiement() != null && "paye".equals(p.getStatut()))
            .collect(Collectors.groupingBy(
                p -> YearMonth.from(p.getDatePaiement()),
                Collectors.summingDouble(Paiement::getMontant)
            ));

        return monthlyRevenue.entrySet().stream()
            .map(entry -> {
                Map<String, Object> monthData = new HashMap<>();
                monthData.put("month", entry.getKey().toString());
                monthData.put("revenue", entry.getValue());
                monthData.put("year", entry.getKey().getYear());
                monthData.put("monthNumber", entry.getKey().getMonthValue());
                return monthData;
            })
            .sorted((a, b) -> ((String) a.get("month")).compareTo((String) b.get("month")))
            .collect(Collectors.toList());
    }

    public List<Map<String, Object>> getRevenueByBuilding() {
        List<Immeuble> buildings = immeubleService.findAll();
        List<UniteLocation> units = uniteLocationService.findAll();
        List<Contrat> contracts = contratService.findAll();

        return buildings.stream()
            .map(building -> {
                List<UniteLocation> buildingUnits = units.stream()
                    .filter(u -> u.getImmeuble() != null && u.getImmeuble().getId().equals(building.getId()))
                    .collect(Collectors.toList());

                double buildingRevenue = contracts.stream()
                    .filter(c -> buildingUnits.stream().anyMatch(u -> u.getId().equals(c.getUniteLocation().getId())))
                    .flatMap(c -> c.getPaiements() != null ? c.getPaiements().stream() : new ArrayList<Paiement>().stream())
                    .filter(p -> "paye".equals(p.getStatut()))
                    .mapToDouble(Paiement::getMontant)
                    .sum();

                Map<String, Object> buildingData = new HashMap<>();
                buildingData.put("buildingId", building.getId());
                buildingData.put("buildingName", building.getNom());
                buildingData.put("address", building.getAdresse());
                buildingData.put("revenue", buildingRevenue);
                buildingData.put("unitCount", buildingUnits.size());
                
                return buildingData;
            })
            .sorted((a, b) -> Double.compare((Double) b.get("revenue"), (Double) a.get("revenue")))
            .collect(Collectors.toList());
    }

    // ======================= OCCUPANCY ANALYTICS =======================

    public Map<String, Object> getOccupancyAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        List<UniteLocation> allUnits = uniteLocationService.findAll();
        
        long totalUnits = allUnits.size();
        long occupiedUnits = allUnits.stream()
            .filter(u -> "occupe".equals(u.getStatut()))
            .count();
        long availableUnits = allUnits.stream()
            .filter(u -> "disponible".equals(u.getStatut()))
            .count();
        long maintenanceUnits = allUnits.stream()
            .filter(u -> "maintenance".equals(u.getStatut()))
            .count();

        double occupancyRate = totalUnits > 0 ? (occupiedUnits * 100.0) / totalUnits : 0;

        analytics.put("totalUnits", totalUnits);
        analytics.put("occupiedUnits", occupiedUnits);
        analytics.put("availableUnits", availableUnits);
        analytics.put("maintenanceUnits", maintenanceUnits);
        analytics.put("occupancyRate", occupancyRate);

        // Occupancy by building
        analytics.put("occupancyByBuilding", getOccupancyByBuilding());

        // Unit type distribution by pieces count
        Map<String, Long> unitTypeDistribution = allUnits.stream()
            .collect(Collectors.groupingBy(
                u -> u.getPieces() + " pièces",
                Collectors.counting()));
        analytics.put("unitTypeDistribution", unitTypeDistribution);

        return analytics;
    }

    public List<Map<String, Object>> getOccupancyByBuilding() {
        List<Immeuble> buildings = immeubleService.findAll();
        List<UniteLocation> units = uniteLocationService.findAll();

        return buildings.stream()
            .map(building -> {
                List<UniteLocation> buildingUnits = units.stream()
                    .filter(u -> u.getImmeuble() != null && u.getImmeuble().getId().equals(building.getId()))
                    .collect(Collectors.toList());

                long totalUnits = buildingUnits.size();
                long occupiedUnits = buildingUnits.stream()
                    .filter(u -> "occupe".equals(u.getStatut()))
                    .count();

                double occupancyRate = totalUnits > 0 ? (occupiedUnits * 100.0) / totalUnits : 0;

                Map<String, Object> buildingData = new HashMap<>();
                buildingData.put("buildingId", building.getId());
                buildingData.put("buildingName", building.getNom());
                buildingData.put("totalUnits", totalUnits);
                buildingData.put("occupiedUnits", occupiedUnits);
                buildingData.put("occupancyRate", occupancyRate);

                return buildingData;
            })
            .sorted((a, b) -> Double.compare((Double) b.get("occupancyRate"), (Double) a.get("occupancyRate")))
            .collect(Collectors.toList());
    }

    // ======================= TENANT ANALYTICS =======================

    public Map<String, Object> getTenantAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        List<Locataire> tenants = locataireService.findAll();
        List<Contrat> contracts = contratService.findAll();

        analytics.put("totalTenants", tenants.size());
        analytics.put("activeTenants", getActiveTenants(contracts).size());

        // Tenant retention analysis
        analytics.put("averageContractDuration", calculateAverageContractDuration(contracts));
        analytics.put("renewalRate", calculateRenewalRate(contracts));

        // Payment behavior analysis
        analytics.put("paymentBehavior", analyzePaymentBehavior());

        return analytics;
    }

    private List<Locataire> getActiveTenants(List<Contrat> contracts) {
        LocalDate now = LocalDate.now();
        return contracts.stream()
            .filter(c -> c.getDateFin().isAfter(now))
            .map(Contrat::getLocataire)
            .distinct()
            .collect(Collectors.toList());
    }

    private double calculateAverageContractDuration(List<Contrat> contracts) {
        return contracts.stream()
            .filter(c -> c.getDateDebut() != null && c.getDateFin() != null)
            .mapToLong(c -> ChronoUnit.DAYS.between(c.getDateDebut(), c.getDateFin()))
            .average()
            .orElse(0.0);
    }

    private double calculateRenewalRate(List<Contrat> contracts) {
        // Simplified renewal rate calculation
        // In a real implementation, you'd track actual renewals
        LocalDate oneYearAgo = LocalDate.now().minusYears(1);
        long expiredContracts = contracts.stream()
            .filter(c -> c.getDateFin().isBefore(LocalDate.now()) && c.getDateFin().isAfter(oneYearAgo))
            .count();

        if (expiredContracts == 0) return 0.0;

        // Estimate renewals based on current active contracts with same tenants
        long renewedContracts = contracts.stream()
            .filter(c -> c.getDateDebut().isAfter(oneYearAgo))
            .map(Contrat::getLocataire)
            .distinct()
            .count();

        return (renewedContracts * 100.0) / expiredContracts;
    }

    private Map<String, Object> analyzePaymentBehavior() {
        List<Paiement> payments = paiementService.findAll();
        
        Map<String, Object> behavior = new HashMap<>();
        
        long totalPayments = payments.size();
        long onTimePayments = payments.stream()
            .filter(p -> "paye".equals(p.getStatut()))
            .count();
        long latePayments = payments.stream()
            .filter(p -> "en_retard".equals(p.getStatut()))
            .count();
        long pendingPayments = payments.stream()
            .filter(p -> "en_attente".equals(p.getStatut()))
            .count();

        behavior.put("totalPayments", totalPayments);
        behavior.put("onTimePayments", onTimePayments);
        behavior.put("latePayments", latePayments);
        behavior.put("pendingPayments", pendingPayments);
        
        if (totalPayments > 0) {
            behavior.put("onTimeRate", (onTimePayments * 100.0) / totalPayments);
            behavior.put("lateRate", (latePayments * 100.0) / totalPayments);
            behavior.put("pendingRate", (pendingPayments * 100.0) / totalPayments);
        }

        return behavior;
    }

    // ======================= USER ANALYTICS =======================

    public Map<String, Object> getUserAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        long totalUsers = userRepository.count();
        analytics.put("totalUsers", totalUsers);
        
        // Role distribution
        Map<String, Long> roleDistribution = new HashMap<>();
        roleDistribution.put("ADMIN", userRepository.countByRole(Role.ADMIN));
        roleDistribution.put("OWNER", userRepository.countByRole(Role.OWNER));
        roleDistribution.put("TENANT", userRepository.countByRole(Role.TENANT));
        analytics.put("roleDistribution", roleDistribution);

        // Active vs inactive users
        long activeUsers = userRepository.countByEnabled(true);
        long inactiveUsers = userRepository.countByEnabled(false);
        analytics.put("activeUsers", activeUsers);
        analytics.put("inactiveUsers", inactiveUsers);

        // User growth analysis
        analytics.put("userGrowth", getUserGrowthAnalytics());

        return analytics;
    }

    private List<Map<String, Object>> getUserGrowthAnalytics() {
        List<Map<String, Object>> growthData = new ArrayList<>();
        
        for (int i = 11; i >= 0; i--) {
            LocalDate monthStart = LocalDate.now().minusMonths(i).withDayOfMonth(1);
            long newUsers = userRepository.countUsersCreatedAfter(monthStart);
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", YearMonth.from(monthStart).toString());
            monthData.put("newUsers", newUsers);
            growthData.add(monthData);
        }
        
        return growthData;
    }

    // ======================= COMPREHENSIVE REPORTS =======================

    public Map<String, Object> generateComprehensiveReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        
        report.put("generatedAt", LocalDate.now());
        report.put("reportPeriod", Map.of("start", startDate, "end", endDate));
        
        // Financial summary
        report.put("financialSummary", getRevenueAnalytics(startDate, endDate));
        
        // Occupancy summary
        report.put("occupancySummary", getOccupancyAnalytics());
        
        // Tenant summary
        report.put("tenantSummary", getTenantAnalytics());
        
        // User summary
        report.put("userSummary", getUserAnalytics());
        
        // Top performers
        report.put("topPerformingBuildings", getRevenueByBuilding().stream()
            .limit(5)
            .collect(Collectors.toList()));
        
        // Key metrics
        Map<String, Object> keyMetrics = new HashMap<>();
        keyMetrics.put("totalRevenue", ((Map<String, Object>) report.get("financialSummary")).get("totalRevenue"));
        keyMetrics.put("occupancyRate", ((Map<String, Object>) report.get("occupancySummary")).get("occupancyRate"));
        keyMetrics.put("activeTenants", ((Map<String, Object>) report.get("tenantSummary")).get("activeTenants"));
        keyMetrics.put("totalProperties", immeubleService.findAll().size());
        report.put("keyMetrics", keyMetrics);
        
        return report;
    }

    // ======================= FORECASTING =======================

    public Map<String, Object> getRevenueForecast(int months) {
        Map<String, Object> forecast = new HashMap<>();
        
        // Simple linear regression forecast based on historical data
        List<Map<String, Object>> historicalData = getMonthlyRevenueBreakdown(paiementService.findAll());
        
        if (historicalData.size() >= 3) {
            // Calculate trend
            double totalRevenue = historicalData.stream()
                .mapToDouble(data -> (Double) data.get("revenue"))
                .sum();
            double averageMonthlyRevenue = totalRevenue / historicalData.size();
            
            // Simple trend calculation
            double trend = 0.0;
            if (historicalData.size() >= 2) {
                double firstHalf = historicalData.stream()
                    .limit(historicalData.size() / 2)
                    .mapToDouble(data -> (Double) data.get("revenue"))
                    .average()
                    .orElse(0.0);
                
                double secondHalf = historicalData.stream()
                    .skip(historicalData.size() / 2)
                    .mapToDouble(data -> (Double) data.get("revenue"))
                    .average()
                    .orElse(0.0);
                
                trend = (secondHalf - firstHalf) / (historicalData.size() / 2.0);
            }
            
            // Generate forecast
            List<Map<String, Object>> forecastData = new ArrayList<>();
            for (int i = 1; i <= months; i++) {
                YearMonth futureMonth = YearMonth.now().plusMonths(i);
                double forecastRevenue = Math.max(0, averageMonthlyRevenue + (trend * i));
                
                Map<String, Object> monthForecast = new HashMap<>();
                monthForecast.put("month", futureMonth.toString());
                monthForecast.put("forecastRevenue", forecastRevenue);
                monthForecast.put("confidence", Math.max(0.5, 1.0 - (i * 0.1))); // Decreasing confidence
                forecastData.add(monthForecast);
            }
            
            forecast.put("forecastData", forecastData);
            forecast.put("averageMonthlyRevenue", averageMonthlyRevenue);
            forecast.put("trend", trend);
            forecast.put("basedOnMonths", historicalData.size());
        } else {
            forecast.put("error", "Données insuffisantes pour générer une prévision");
        }
        
        return forecast;
    }

    // ======================= PERFORMANCE INDICATORS =======================

    public Map<String, Object> getKPIs() {
        Map<String, Object> kpis = new HashMap<>();
        
        // Revenue KPIs
        double monthlyRevenue = calculateMonthlyRevenue();
        double totalRevenue = calculateTotalRevenue();
        kpis.put("monthlyRevenue", monthlyRevenue);
        kpis.put("totalRevenue", totalRevenue);
        
        // Occupancy KPIs
        double occupancyRate = calculateOccupancyRate();
        kpis.put("occupancyRate", occupancyRate);
        
        // Payment KPIs
        Map<String, Object> paymentBehavior = analyzePaymentBehavior();
        kpis.put("onTimePaymentRate", paymentBehavior.get("onTimeRate"));
        
        // Customer KPIs
        kpis.put("totalTenants", locataireService.findAll().size());
        kpis.put("activeTenants", getActiveTenants(contratService.findAll()).size());
        
        // Portfolio KPIs
        kpis.put("totalProperties", immeubleService.findAll().size());
        kpis.put("totalUnits", uniteLocationService.findAll().size());
        
        return kpis;
    }

    private double calculateMonthlyRevenue() {
        LocalDate now = LocalDate.now();
        return contratService.findAll().stream()
            .filter(c -> c.getDateFin().isAfter(now))
            .mapToDouble(Contrat::getMontant)
            .sum();
    }

    private double calculateTotalRevenue() {
        return contratService.findAll().stream()
            .flatMap(c -> c.getPaiements() != null ? c.getPaiements().stream() : new ArrayList<Paiement>().stream())
            .filter(p -> "paye".equals(p.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();
    }

    private double calculateOccupancyRate() {
        List<UniteLocation> allUnits = uniteLocationService.findAll();
        if (allUnits.isEmpty()) return 0.0;
        
        long occupiedUnits = allUnits.stream()
            .filter(u -> "occupe".equals(u.getStatut()))
            .count();
        
        return (occupiedUnits * 100.0) / allUnits.size();
    }
}