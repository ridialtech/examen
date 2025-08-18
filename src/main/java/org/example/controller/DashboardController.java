package org.example.controller;

import org.example.service.*;
import org.example.diti4_examen_java.model.User;
import org.example.model.Utilisateur;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Controller
public class DashboardController {

    private final ImmeubleService immeubleService;
    private final UniteLocationService uniteLocationService;
    private final ContratService contratService;
    private final PaiementService paiementService;
    private final LocataireService locataireService;
    private final OwnerService ownerService;
    private final UtilisateurService utilisateurService;
    private final LocationRequestService locationRequestService;

    public DashboardController(ImmeubleService immeubleService,
                             UniteLocationService uniteLocationService,
                             ContratService contratService,
                             PaiementService paiementService,
                             LocataireService locataireService,
                             OwnerService ownerService,
                             UtilisateurService utilisateurService,
                             LocationRequestService locationRequestService) {
        this.immeubleService = immeubleService;
        this.uniteLocationService = uniteLocationService;
        this.contratService = contratService;
        this.paiementService = paiementService;
        this.locataireService = locataireService;
        this.ownerService = ownerService;
        this.utilisateurService = utilisateurService;
        this.locationRequestService = locationRequestService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String role = auth.getAuthorities().iterator().next().getAuthority();
        
        // Loi de Miller (7±2) - Limitons les informations affichées
        // Loi de la proximité - Groupons les éléments liés
        
        if (role.equals("ROLE_ADMIN")) {
            return setupAdminDashboard(model);
        } else if (role.equals("ROLE_OWNER")) {
            return setupOwnerDashboard(model);
        } else if (role.equals("ROLE_TENANT")) {
            return setupTenantDashboard(model, auth.getName());
        }
        
        // Fallback pour utilisateurs non authentifiés (Loi de Fitts - accès facile)
        return setupPublicLanding(model);
    }
    
    private String setupAdminDashboard(Model model) {
        // Vue d'ensemble complète pour l'admin (Loi de la hiérarchie)
        model.addAttribute("userRole", "ADMIN");
        model.addAttribute("dashboardType", "admin");
        
        // Statistiques globales
        model.addAttribute("totalImmeubles", immeubleService.findAll().size());
        model.addAttribute("totalUnites", uniteLocationService.findAll().size());
        model.addAttribute("totalLocataires", locataireService.findAll().size());
        model.addAttribute("totalContrats", contratService.findAll().size());
        
        // Revenus et analytics avancés
        model.addAttribute("revenusMensuels", calculateMonthlyRevenue());
        model.addAttribute("tauxOccupation", calculateOccupancyRate());

        model.addAttribute("pendingRequests", locationRequestService.findPending());

        return "dashboard/admin-dashboard";
    }
    
    private String setupOwnerDashboard(Model model) {
        // Dashboard optimisé propriétaire (Loi de la focalisation)
        model.addAttribute("userRole", "OWNER"); 
        model.addAttribute("dashboardType", "owner");
        
        User owner = getCurrentOwnerUser();
        
        if (owner != null) {
            // Portfolio overview with advanced analytics
            OwnerService.PortfolioSummary portfolio = ownerService.getPortfolioSummary(owner);
            model.addAttribute("portfolioSummary", portfolio);

            model.addAttribute("ownerRequests", locationRequestService.findPendingByOwner(owner.getId()));
            
            // Key performance metrics
            OwnerService.OccupancyMetrics occupancy = ownerService.getOccupancyMetrics(owner);
            OwnerService.PaymentMetrics payments = ownerService.getPaymentMetrics(owner);
            OwnerService.MaintenanceMetrics maintenance = ownerService.getMaintenanceMetrics(owner);
            
            model.addAttribute("occupancyMetrics", occupancy);
            model.addAttribute("paymentMetrics", payments);
            model.addAttribute("maintenanceMetrics", maintenance);
            
            // Financial analytics
            LocalDate startOfMonth = LocalDate.now().withDayOfMonth(1);
            LocalDate endOfMonth = LocalDate.now();
            BigDecimal monthlyRevenue = ownerService.getTotalRevenue(owner, startOfMonth, endOfMonth);
            BigDecimal monthlyExpenses = ownerService.getTotalExpenses(owner, startOfMonth, endOfMonth);
            BigDecimal monthlyProfit = monthlyRevenue.subtract(monthlyExpenses);
            Double averageROI = ownerService.getAverageROI(owner);
            
            model.addAttribute("monthlyRevenue", monthlyRevenue);
            model.addAttribute("monthlyExpenses", monthlyExpenses);
            model.addAttribute("monthlyProfit", monthlyProfit);
            model.addAttribute("averageROI", averageROI != null ? averageROI : 0.0);
            
            // Action items requiring attention
            var urgentMaintenance = ownerService.getUrgentMaintenanceRequests(owner);
            var overduePayments = ownerService.getOverduePayments(owner);
            var expiringContracts = ownerService.getExpiringContracts(owner, 30);
            var vacantUnits = ownerService.getVacantUnits(owner).stream().limit(6).toList();
            
            model.addAttribute("urgentMaintenance", urgentMaintenance);
            model.addAttribute("overduePayments", overduePayments.stream().limit(5).toList());
            model.addAttribute("expiringContracts", expiringContracts);
            model.addAttribute("unitesALouer", vacantUnits);
            
            // Market intelligence and recommendations
            var recommendations = ownerService.getPropertyRecommendations(owner);
            model.addAttribute("recommendations", recommendations.stream().limit(3).toList());
            
            // Set traditional attributes for backward compatibility
            model.addAttribute("totalImmeubles", portfolio.getTotalProperties());
            model.addAttribute("totalUnites", portfolio.getTotalUnits());
            model.addAttribute("unitesDisponibles", portfolio.getVacantUnits());
            model.addAttribute("contratsActifs", portfolio.getOccupiedUnits());
            model.addAttribute("paiementsEnAttente", overduePayments.stream().limit(5).toList());
        } else {
            // Fallback to original implementation for non-owner users
            var allUnites = uniteLocationService.findAll();
            model.addAttribute("totalImmeubles", immeubleService.findAll().size());
            model.addAttribute("totalUnites", allUnites.size());
            model.addAttribute("unitesDisponibles", allUnites.stream()
                .filter(u -> "disponible".equals(u.getStatut())).count());
            model.addAttribute("contratsActifs", contratService.findAll().stream()
                .filter(c -> c.getDateFin().isAfter(java.time.LocalDate.now())).count());
            
            model.addAttribute("unitesALouer", uniteLocationService.findAll().stream()
                .filter(u -> "disponible".equals(u.getStatut()))
                .limit(6).toList());
            
            model.addAttribute("paiementsEnAttente", paiementService.findAll().stream()
                .filter(p -> "en_attente".equals(p.getStatut()))
                .limit(5).toList());
        }
            
        return "dashboard/owner-dashboard";
    }
    
    private String setupTenantDashboard(Model model, String userEmail) {
        // Dashboard personnalisé locataire (Loi de la personnalisation)
        model.addAttribute("userRole", "TENANT");
        model.addAttribute("dashboardType", "tenant");
        
        // Données spécifiques au locataire connecté
        var locataire = locataireService.findByEmail(userEmail);
        if (locataire != null) {
            var mesContrats = contratService.findByLocataire(locataire);
            model.addAttribute("mesContrats", mesContrats);
            // Temporairement commenté jusqu'à implémentation de findByContratIn
            // model.addAttribute("mesPaiements", paiementService.findByContratIn(mesContrats));
        }
        
        return "dashboard/tenant-dashboard";
    }
    
    private String setupPublicLanding(Model model) {
        // Landing page publique attractive (Loi de la première impression)
        model.addAttribute("userRole", "PUBLIC");
        model.addAttribute("dashboardType", "public");
        
        // Showcase des propriétés disponibles
        model.addAttribute("unitesDisponibles", uniteLocationService.findAll().stream()
            .filter(u -> "disponible".equals(u.getStatut()))
            .limit(8).toList());
            
        model.addAttribute("immeublesFeatured", immeubleService.findAll(PageRequest.of(0, 4)).getContent());
        
        return "landing";
    }
    
    // Helper methods pour les calculs
    private double calculateMonthlyRevenue() {
        return contratService.findAll().stream()
            .filter(c -> c.getDateFin().isAfter(java.time.LocalDate.now()))
            .mapToDouble(c -> c.getMontant())
            .sum();
    }
    
    private double calculateOccupancyRate() {
        long totalUnites = uniteLocationService.findAll().size();
        long unitesOccupees = uniteLocationService.findAll().stream()
            .filter(u -> "occupe".equals(u.getStatut()))
            .count();
        return totalUnites > 0 ? (unitesOccupees * 100.0) / totalUnites : 0;
    }
    
    // Helper method to get current authenticated user as User object
    private User getCurrentOwnerUser() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            
            Utilisateur utilisateur = utilisateurService.findByEmail(email);
            if (utilisateur != null) {
                // Convert Utilisateur to User - this is a temporary solution
                User user = new User();
                user.setId(utilisateur.getId());
                user.setEmail(utilisateur.getEmail());
                // user.setFirstName(utilisateur.getNom()); // Method doesn't exist
                // user.setLastName(utilisateur.getPrenom()); // Method doesn't exist
                return user;
            }
        } catch (Exception e) {
            // Log the error and return null to fallback to original implementation
            System.err.println("Error getting current owner user: " + e.getMessage());
        }
        return null;
    }
}