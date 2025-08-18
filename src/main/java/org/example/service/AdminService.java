package org.example.service;

import org.example.diti4_examen_java.model.Role;
import org.example.diti4_examen_java.model.User;
import org.example.diti4_examen_java.repository.UserRepository;
import org.example.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdminService {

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
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    // ======================= USER MANAGEMENT =======================

    public Page<User> getAllUsers(Pageable pageable) {
        return userRepository.findAll(pageable);
    }

    public Page<User> searchUsers(String search, String roleFilter, Pageable pageable) {
        if (search != null && !search.trim().isEmpty() && roleFilter != null && !roleFilter.trim().isEmpty()) {
            Role role = Role.valueOf(roleFilter);
            return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseAndRole(
                search, search, search, role, pageable);
        } else if (search != null && !search.trim().isEmpty()) {
            return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                search, search, search, pageable);
        } else if (roleFilter != null && !roleFilter.trim().isEmpty()) {
            Role role = Role.valueOf(roleFilter);
            return userRepository.findByRole(role, pageable);
        }
        return userRepository.findAll(pageable);
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public User createUser(User user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setCreatedAt(LocalDate.now());
        user.setEnabled(true);
        return userRepository.save(user);
    }

    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
        
        user.setFirstName(userDetails.getFirstName());
        user.setLastName(userDetails.getLastName());
        user.setEmail(userDetails.getEmail());
        user.setRole(userDetails.getRole());
        user.setEnabled(userDetails.isEnabled());
        
        if (userDetails.getPassword() != null && !userDetails.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userDetails.getPassword()));
        }
        
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        userRepository.deleteById(id);
    }

    public User toggleUserStatus(Long id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé avec l'ID: " + id));
        user.setEnabled(!user.isEnabled());
        return userRepository.save(user);
    }

    // ======================= DASHBOARD ANALYTICS =======================

    public Map<String, Object> getDashboardData() {
        Map<String, Object> dashboardData = new HashMap<>();
        
        // Statistics principales
        dashboardData.put("totalUsers", userRepository.count());
        dashboardData.put("totalImmeubles", immeubleService.findAll().size());
        dashboardData.put("totalUnites", uniteLocationService.findAll().size());
        dashboardData.put("totalContrats", contratService.findAll().size());
        dashboardData.put("totalLocataires", locataireService.findAll().size());
        
        // Revenue analytics
        dashboardData.put("totalRevenue", calculateTotalRevenue());
        dashboardData.put("monthlyRevenue", calculateMonthlyRevenue());
        dashboardData.put("occupancyRate", calculateOccupancyRate());
        
        // Recent activities
        dashboardData.put("recentPayments", getRecentPayments(5));
        dashboardData.put("upcomingExpiries", getUpcomingContractExpiries(5));
        dashboardData.put("overduePayments", getOverduePayments(5));
        
        // Chart data
        dashboardData.put("monthlyRevenueChart", getMonthlyRevenueChartData());
        dashboardData.put("userRoleDistribution", getUserRoleDistribution());
        dashboardData.put("paymentStatusDistribution", getPaymentStatusDistribution());
        
        return dashboardData;
    }

    public Map<String, Long> getUserStatistics() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", userRepository.count());
        stats.put("admin", userRepository.countByRole(Role.ADMIN));
        stats.put("owner", userRepository.countByRole(Role.OWNER));
        stats.put("tenant", userRepository.countByRole(Role.TENANT));
        stats.put("active", userRepository.countByEnabled(true));
        stats.put("inactive", userRepository.countByEnabled(false));
        stats.put("newThisMonth", userRepository.countUsersCreatedAfter(LocalDate.now().withDayOfMonth(1)));
        return stats;
    }

    // ======================= FINANCIAL ANALYTICS =======================

    public double calculateTotalRevenue() {
        return contratService.findAll().stream()
            .flatMap(contrat -> contrat.getPaiements() != null ? contrat.getPaiements().stream() : new ArrayList<Paiement>().stream())
            .filter(paiement -> "paye".equals(paiement.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();
    }

    public double calculateMonthlyRevenue() {
        LocalDate now = LocalDate.now();
        return contratService.findAll().stream()
            .filter(contrat -> contrat.getDateFin().isAfter(now))
            .mapToDouble(Contrat::getMontant)
            .sum();
    }

    public double calculateOccupancyRate() {
        List<UniteLocation> allUnits = uniteLocationService.findAll();
        if (allUnits.isEmpty()) return 0.0;
        
        long occupiedUnits = allUnits.stream()
            .filter(unite -> "occupe".equals(unite.getStatut()))
            .count();
        
        return (occupiedUnits * 100.0) / allUnits.size();
    }

    public Map<String, Object> getFinancialReport(LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = new HashMap<>();
        
        List<Paiement> paiements = paiementService.findAll().stream()
            .filter(p -> p.getDatePaiement() != null &&
                        (startDate == null || !p.getDatePaiement().isBefore(startDate)) &&
                        (endDate == null || !p.getDatePaiement().isAfter(endDate)))
            .collect(Collectors.toList());
        
        double totalRevenue = paiements.stream()
            .filter(p -> "paye".equals(p.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();
        
        double pendingRevenue = paiements.stream()
            .filter(p -> "en_attente".equals(p.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();
        
        double overdueRevenue = paiements.stream()
            .filter(p -> "en_retard".equals(p.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();
        
        report.put("totalRevenue", totalRevenue);
        report.put("pendingRevenue", pendingRevenue);
        report.put("overdueRevenue", overdueRevenue);
        report.put("totalPossibleRevenue", totalRevenue + pendingRevenue + overdueRevenue);
        report.put("paymentCount", paiements.size());
        report.put("period", Map.of("start", startDate, "end", endDate));
        
        return report;
    }

    // ======================= PROPERTY ANALYTICS =======================

    public Map<String, Object> getPropertyAnalytics() {
        Map<String, Object> analytics = new HashMap<>();
        
        List<Immeuble> immeubles = immeubleService.findAll();
        List<UniteLocation> unites = uniteLocationService.findAll();
        
        analytics.put("totalBuildings", immeubles.size());
        analytics.put("totalUnits", unites.size());
        analytics.put("availableUnits", unites.stream()
            .filter(u -> "disponible".equals(u.getStatut()))
            .count());
        analytics.put("occupiedUnits", unites.stream()
            .filter(u -> "occupe".equals(u.getStatut()))
            .count());
        analytics.put("maintenanceUnits", unites.stream()
            .filter(u -> "maintenance".equals(u.getStatut()))
            .count());
        
        // Unit type distribution by pieces count (since type field doesn't exist)
        Map<String, Long> unitTypeDistribution = unites.stream()
            .collect(Collectors.groupingBy(
                unite -> unite.getPieces() + " pièces",
                Collectors.counting()));
        analytics.put("unitTypeDistribution", unitTypeDistribution);
        
        // Building performance
        List<Map<String, Object>> buildingPerformance = immeubles.stream()
            .map(immeuble -> {
                Map<String, Object> performance = new HashMap<>();
                performance.put("id", immeuble.getId());
                performance.put("nom", immeuble.getNom());
                performance.put("adresse", immeuble.getAdresse());
                
                List<UniteLocation> buildingUnits = unites.stream()
                    .filter(u -> u.getImmeuble() != null && u.getImmeuble().getId().equals(immeuble.getId()))
                    .collect(Collectors.toList());
                
                performance.put("totalUnits", buildingUnits.size());
                performance.put("occupiedUnits", buildingUnits.stream()
                    .filter(u -> "occupe".equals(u.getStatut()))
                    .count());
                performance.put("occupancyRate", buildingUnits.isEmpty() ? 0 :
                    (buildingUnits.stream().filter(u -> "occupe".equals(u.getStatut())).count() * 100.0) / buildingUnits.size());
                
                return performance;
            })
            .collect(Collectors.toList());
        
        analytics.put("buildingPerformance", buildingPerformance);
        
        return analytics;
    }

    // ======================= RECENT ACTIVITIES =======================

    public List<Paiement> getRecentPayments(int limit) {
        return paiementService.findAll().stream()
            .filter(p -> p.getDatePaiement() != null)
            .sorted((p1, p2) -> p2.getDatePaiement().compareTo(p1.getDatePaiement()))
            .limit(limit)
            .collect(Collectors.toList());
    }

    public List<Contrat> getUpcomingContractExpiries(int limit) {
        LocalDate now = LocalDate.now();
        LocalDate in30Days = now.plusDays(30);
        
        return contratService.findAll().stream()
            .filter(c -> c.getDateFin().isAfter(now) && c.getDateFin().isBefore(in30Days))
            .sorted(Comparator.comparing(Contrat::getDateFin))
            .limit(limit)
            .collect(Collectors.toList());
    }

    public List<Paiement> getOverduePayments(int limit) {
        return paiementService.findAll().stream()
            .filter(p -> "en_retard".equals(p.getStatut()))
            .sorted((p1, p2) -> {
                if (p1.getDatePaiement() == null && p2.getDatePaiement() == null) return 0;
                if (p1.getDatePaiement() == null) return 1;
                if (p2.getDatePaiement() == null) return -1;
                return p1.getDatePaiement().compareTo(p2.getDatePaiement());
            })
            .limit(limit)
            .collect(Collectors.toList());
    }

    // ======================= CHART DATA =======================

    public List<Map<String, Object>> getMonthlyRevenueChartData() {
        List<Map<String, Object>> chartData = new ArrayList<>();
        
        for (int i = 11; i >= 0; i--) {
            YearMonth month = YearMonth.now().minusMonths(i);
            LocalDate startDate = month.atDay(1);
            LocalDate endDate = month.atEndOfMonth();
            
            double monthRevenue = paiementService.findAll().stream()
                .filter(p -> p.getDatePaiement() != null &&
                           !p.getDatePaiement().isBefore(startDate) &&
                           !p.getDatePaiement().isAfter(endDate) &&
                           "paye".equals(p.getStatut()))
                .mapToDouble(Paiement::getMontant)
                .sum();
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", month.toString());
            monthData.put("revenue", monthRevenue);
            chartData.add(monthData);
        }
        
        return chartData;
    }

    public Map<String, Long> getUserRoleDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("ADMIN", userRepository.countByRole(Role.ADMIN));
        distribution.put("OWNER", userRepository.countByRole(Role.OWNER));
        distribution.put("TENANT", userRepository.countByRole(Role.TENANT));
        return distribution;
    }

    public Map<String, Long> getPaymentStatusDistribution() {
        List<Paiement> allPayments = paiementService.findAll();
        
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("paye", allPayments.stream()
            .filter(p -> "paye".equals(p.getStatut()))
            .count());
        distribution.put("en_attente", allPayments.stream()
            .filter(p -> "en_attente".equals(p.getStatut()))
            .count());
        distribution.put("en_retard", allPayments.stream()
            .filter(p -> "en_retard".equals(p.getStatut()))
            .count());
        
        return distribution;
    }

    // ======================= SYSTEM MONITORING =======================

    public Map<String, Object> getSystemHealthInfo() {
        Map<String, Object> health = new HashMap<>();
        
        // Database connectivity (basic check)
        try {
            long userCount = userRepository.count();
            health.put("database", Map.of("status", "healthy", "userCount", userCount));
        } catch (Exception e) {
            health.put("database", Map.of("status", "unhealthy", "error", e.getMessage()));
        }
        
        // Memory information
        Runtime runtime = Runtime.getRuntime();
        long maxMemory = runtime.maxMemory();
        long totalMemory = runtime.totalMemory();
        long freeMemory = runtime.freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        health.put("memory", Map.of(
            "total", totalMemory,
            "used", usedMemory,
            "free", freeMemory,
            "max", maxMemory,
            "usagePercent", (usedMemory * 100.0) / totalMemory
        ));
        
        // System properties
        health.put("system", Map.of(
            "javaVersion", System.getProperty("java.version"),
            "osName", System.getProperty("os.name"),
            "osVersion", System.getProperty("os.version"),
            "availableProcessors", Runtime.getRuntime().availableProcessors()
        ));
        
        return health;
    }

    // ======================= BULK OPERATIONS =======================

    public Map<String, Object> bulkUserOperation(String operation, List<Long> userIds) {
        Map<String, Object> result = new HashMap<>();
        List<String> errors = new ArrayList<>();
        int successCount = 0;
        
        for (Long userId : userIds) {
            try {
                Optional<User> userOpt = userRepository.findById(userId);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    switch (operation) {
                        case "activate":
                            user.setEnabled(true);
                            userRepository.save(user);
                            successCount++;
                            break;
                        case "deactivate":
                            user.setEnabled(false);
                            userRepository.save(user);
                            successCount++;
                            break;
                        case "delete":
                            userRepository.deleteById(userId);
                            successCount++;
                            break;
                        default:
                            errors.add("Opération non reconnue: " + operation);
                    }
                } else {
                    errors.add("Utilisateur non trouvé: " + userId);
                }
            } catch (Exception e) {
                errors.add("Erreur pour l'utilisateur " + userId + ": " + e.getMessage());
            }
        }
        
        result.put("successCount", successCount);
        result.put("errorCount", errors.size());
        result.put("errors", errors);
        result.put("totalProcessed", userIds.size());
        
        return result;
    }
}