package org.example.controller;

import org.example.model.*;
import org.example.diti4_examen_java.model.User;
import org.example.service.OwnerService;
import org.example.service.UtilisateurService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/owner")
@PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
public class OwnerController {

    private final OwnerService ownerService;
    private final UtilisateurService utilisateurService;

    public OwnerController(OwnerService ownerService, UtilisateurService utilisateurService) {
        this.ownerService = ownerService;
        this.utilisateurService = utilisateurService;
    }

    // Portfolio Management
    @GetMapping("/portfolio")
    public String portfolio(Model model) {
        User owner = getCurrentUser();
        
        OwnerService.PortfolioSummary summary = ownerService.getPortfolioSummary(owner);
        List<Immeuble> properties = ownerService.getOwnerProperties(owner);
        
        model.addAttribute("portfolioSummary", summary);
        model.addAttribute("properties", properties);
        model.addAttribute("pageTitle", "Mon Portefeuille");
        
        return "owner/portfolio";
    }

    @GetMapping("/portfolio/property/{id}")
    public String propertyDetails(@PathVariable Long id, Model model) {
        User owner = getCurrentUser();
        
        OwnerService.PropertyPerformance performance = ownerService.getPropertyPerformance(owner, id);
        if (performance == null) {
            return "redirect:/owner/portfolio?error=property_not_found";
        }
        
        model.addAttribute("property", performance.getImmeuble());
        model.addAttribute("performance", performance);
        model.addAttribute("pageTitle", "Détails - " + performance.getImmeuble().getNom());
        
        return "owner/property-details";
    }

    // Financial Analytics
    @GetMapping("/finances")
    public String finances(Model model, 
                          @RequestParam(defaultValue = "12") int months) {
        User owner = getCurrentUser();
        
        List<FinancialReport> reports = ownerService.getReportsHistory(owner, months);
        OwnerService.PaymentMetrics paymentMetrics = ownerService.getPaymentMetrics(owner);
        
        // Calculate summary metrics
        BigDecimal totalRevenue = reports.stream()
                .map(FinancialReport::getRevenuTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal totalExpenses = reports.stream()
                .map(FinancialReport::getDepensesTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        model.addAttribute("reports", reports);
        model.addAttribute("paymentMetrics", paymentMetrics);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("totalExpenses", totalExpenses);
        model.addAttribute("netProfit", totalRevenue.subtract(totalExpenses));
        model.addAttribute("averageROI", ownerService.getAverageROI(owner));
        model.addAttribute("pageTitle", "Analyses Financières");
        
        return "owner/finances";
    }

    @GetMapping("/finances/report/{year}/{month}")
    public String monthlyReport(@PathVariable int year, @PathVariable int month, Model model) {
        User owner = getCurrentUser();
        YearMonth period = YearMonth.of(year, month);
        
        FinancialReport report = ownerService.generateMonthlyReport(owner, period);
        
        model.addAttribute("report", report);
        model.addAttribute("period", period.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        model.addAttribute("pageTitle", "Rapport - " + period.format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        
        return "owner/monthly-report";
    }

    @PostMapping("/finances/generate-report")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> generateReport(@RequestParam String period, 
                                                             @RequestParam(required = false) Long propertyId) {
        User owner = getCurrentUser();
        YearMonth yearMonth = YearMonth.parse(period);
        
        FinancialReport report;
        if (propertyId != null) {
            report = ownerService.generatePropertyReport(owner, propertyId, yearMonth);
        } else {
            report = ownerService.generateMonthlyReport(owner, yearMonth);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("reportId", report.getId());
        response.put("message", "Rapport généré avec succès");
        
        return ResponseEntity.ok(response);
    }

    // Occupancy Analytics
    @GetMapping("/occupancy")
    public String occupancy(Model model) {
        User owner = getCurrentUser();
        
        OwnerService.OccupancyMetrics metrics = ownerService.getOccupancyMetrics(owner);
        List<UniteLocation> vacantUnits = ownerService.getVacantUnits(owner);
        Map<String, Object> trends = ownerService.getOccupancyTrends(owner, 12);
        
        model.addAttribute("occupancyMetrics", metrics);
        model.addAttribute("vacantUnits", vacantUnits);
        model.addAttribute("occupancyTrends", trends);
        model.addAttribute("pageTitle", "Analyse d'Occupation");
        
        return "owner/occupancy";
    }

    // Payment Management
    @GetMapping("/payments")
    public String payments(Model model, 
                          @RequestParam(defaultValue = "all") String status) {
        User owner = getCurrentUser();
        
        OwnerService.PaymentMetrics metrics = ownerService.getPaymentMetrics(owner);
        List<Paiement> overduePayments = ownerService.getOverduePayments(owner);
        BigDecimal projectedRevenue = ownerService.getProjectedRevenue(owner, 6);
        
        model.addAttribute("paymentMetrics", metrics);
        model.addAttribute("overduePayments", overduePayments);
        model.addAttribute("projectedRevenue", projectedRevenue);
        model.addAttribute("currentStatus", status);
        model.addAttribute("pageTitle", "Gestion des Paiements");
        
        return "owner/payments";
    }

    // Maintenance Management
    @GetMapping("/maintenance")
    public String maintenance(Model model, 
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size) {
        User owner = getCurrentUser();
        
        List<MaintenanceRequest> allRequests = ownerService.getMaintenanceRequests(owner);
        List<MaintenanceRequest> urgentRequests = ownerService.getUrgentMaintenanceRequests(owner);
        List<MaintenanceRequest> overdueRequests = ownerService.getOverdueMaintenanceRequests(owner);
        OwnerService.MaintenanceMetrics metrics = ownerService.getMaintenanceMetrics(owner);
        
        // Paginate results
        int start = page * size;
        int end = Math.min(start + size, allRequests.size());
        List<MaintenanceRequest> paginatedRequests = allRequests.subList(start, end);
        
        model.addAttribute("maintenanceRequests", paginatedRequests);
        model.addAttribute("urgentRequests", urgentRequests);
        model.addAttribute("overdueRequests", overdueRequests);
        model.addAttribute("maintenanceMetrics", metrics);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", (allRequests.size() + size - 1) / size);
        model.addAttribute("pageTitle", "Gestion de la Maintenance");
        
        return "owner/maintenance";
    }

    @GetMapping("/maintenance/request/{id}")
    public String maintenanceRequestDetails(@PathVariable Long id, Model model) {
        // This would require a MaintenanceRequestService to fetch by ID
        // For now, return to maintenance list
        return "redirect:/owner/maintenance";
    }

    // Tenant Management
    @GetMapping("/tenants")
    public String tenants(Model model) {
        User owner = getCurrentUser();
        
        List<Locataire> tenants = ownerService.getOwnerTenants(owner);
        OwnerService.TenantMetrics metrics = ownerService.getTenantMetrics(owner);
        List<Contrat> expiringContracts = ownerService.getExpiringContracts(owner, 60); // 60 days ahead
        
        model.addAttribute("tenants", tenants);
        model.addAttribute("tenantMetrics", metrics);
        model.addAttribute("expiringContracts", expiringContracts);
        model.addAttribute("pageTitle", "Gestion des Locataires");
        
        return "owner/tenants";
    }

    // Market Intelligence
    @GetMapping("/market-analysis")
    public String marketAnalysis(Model model, 
                                @RequestParam(defaultValue = "Dakar") String area) {
        User owner = getCurrentUser();
        
        OwnerService.MarketAnalysis analysis = ownerService.getMarketAnalysis(area);
        List<OwnerService.PropertyRecommendation> recommendations = ownerService.getPropertyRecommendations(owner);
        
        model.addAttribute("marketAnalysis", analysis);
        model.addAttribute("recommendations", recommendations);
        model.addAttribute("currentArea", area);
        model.addAttribute("pageTitle", "Intelligence du Marché");
        
        return "owner/market-analysis";
    }

    // API Endpoints for AJAX calls
    @GetMapping("/api/portfolio/summary")
    @ResponseBody
    public OwnerService.PortfolioSummary getPortfolioSummary() {
        User owner = getCurrentUser();
        return ownerService.getPortfolioSummary(owner);
    }

    @GetMapping("/api/occupancy/trends")
    @ResponseBody
    public Map<String, Object> getOccupancyTrends(@RequestParam(defaultValue = "12") int months) {
        User owner = getCurrentUser();
        return ownerService.getOccupancyTrends(owner, months);
    }

    @GetMapping("/api/payment/metrics")
    @ResponseBody
    public OwnerService.PaymentMetrics getPaymentMetrics() {
        User owner = getCurrentUser();
        return ownerService.getPaymentMetrics(owner);
    }

    @GetMapping("/api/maintenance/metrics")
    @ResponseBody
    public OwnerService.MaintenanceMetrics getMaintenanceMetrics() {
        User owner = getCurrentUser();
        return ownerService.getMaintenanceMetrics(owner);
    }

    @GetMapping("/api/revenue/projection")
    @ResponseBody
    public Map<String, Object> getRevenueProjection(@RequestParam(defaultValue = "12") int months) {
        User owner = getCurrentUser();
        BigDecimal projectedRevenue = ownerService.getProjectedRevenue(owner, months);
        
        Map<String, Object> response = new HashMap<>();
        response.put("projectedRevenue", projectedRevenue);
        response.put("months", months);
        response.put("monthlyAverage", projectedRevenue.divide(BigDecimal.valueOf(months), 2, BigDecimal.ROUND_HALF_UP));
        
        return response;
    }

    // Enhanced Dashboard
    @GetMapping("/dashboard")
    public String ownerDashboard(Model model) {
        User owner = getCurrentUser();
        
        // Portfolio overview
        OwnerService.PortfolioSummary portfolio = ownerService.getPortfolioSummary(owner);
        
        // Key metrics
        OwnerService.OccupancyMetrics occupancy = ownerService.getOccupancyMetrics(owner);
        OwnerService.PaymentMetrics payments = ownerService.getPaymentMetrics(owner);
        OwnerService.MaintenanceMetrics maintenance = ownerService.getMaintenanceMetrics(owner);
        
        // Recent data
        List<MaintenanceRequest> urgentMaintenance = ownerService.getUrgentMaintenanceRequests(owner);
        List<Paiement> overduePayments = ownerService.getOverduePayments(owner);
        List<Contrat> expiringContracts = ownerService.getExpiringContracts(owner, 30);
        
        // Financial summary
        LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate endOfMonth = LocalDate.now();
        BigDecimal monthlyRevenue = ownerService.getTotalRevenue(owner, startOfMonth, endOfMonth);
        BigDecimal monthlyExpenses = ownerService.getTotalExpenses(owner, startOfMonth, endOfMonth);
        
        model.addAttribute("portfolioSummary", portfolio);
        model.addAttribute("occupancyMetrics", occupancy);
        model.addAttribute("paymentMetrics", payments);
        model.addAttribute("maintenanceMetrics", maintenance);
        model.addAttribute("urgentMaintenance", urgentMaintenance);
        model.addAttribute("overduePayments", overduePayments);
        model.addAttribute("expiringContracts", expiringContracts);
        model.addAttribute("monthlyRevenue", monthlyRevenue);
        model.addAttribute("monthlyExpenses", monthlyExpenses);
        model.addAttribute("monthlyProfit", monthlyRevenue.subtract(monthlyExpenses));
        model.addAttribute("pageTitle", "Dashboard Propriétaire");
        
        return "owner/dashboard";
    }

    // Utility method to get current authenticated user
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        // Convert to User object - this would need to be implemented in UtilisateurService
        Utilisateur utilisateur = utilisateurService.findByEmail(email);
        if (utilisateur != null) {
            // Convert Utilisateur to User - this is a temporary solution
            // In a real application, you'd want to unify these models or create a proper mapping
            User user = new User();
            user.setId(utilisateur.getId());
            user.setEmail(utilisateur.getEmail());
            // user.setFirstName(utilisateur.getNom()); // Method doesn't exist
            // user.setLastName(utilisateur.getPrenom()); // Method doesn't exist
            return user;
        }
        
        throw new RuntimeException("User not found: " + email);
    }
}