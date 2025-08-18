package org.example.controller;

import org.example.diti4_examen_java.model.User;
import org.example.diti4_examen_java.model.Role;
import org.example.diti4_examen_java.repository.UserRepository;
import org.example.model.*;
import org.example.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminWebController {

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
    private UtilisateurService utilisateurService;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    // =========================== DASHBOARD ADMIN PRINCIPAL ===========================
    
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        // Statistiques globales pour tableau de bord admin
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalImmeubles", immeubleService.findAll().size());
        model.addAttribute("totalUnites", uniteLocationService.findAll().size());
        model.addAttribute("totalContrats", contratService.findAll().size());
        model.addAttribute("totalLocataires", locataireService.findAll().size());
        
        // Analytics avancés
        model.addAttribute("revenusMensuels", calculateTotalMonthlyRevenue());
        model.addAttribute("tauxOccupation", calculateOccupancyRate());
        model.addAttribute("paiementsEnRetard", getPaiementsEnRetard());
        model.addAttribute("contratsExpirantBientot", getContratsExpirantBientot());
        
        // Données pour graphiques
        model.addAttribute("revenusParMois", getRevenuesPerMonth());
        model.addAttribute("occupationParType", getOccupationByType());
        
        // Activité récente
        model.addAttribute("activitesRecentes", getActivitesRecentes());
        
        return "admin/dashboard";
    }

    // =========================== GESTION DES UTILISATEURS ===========================

    @GetMapping("/users")
    public String userManagement(@RequestParam(defaultValue = "0") int page,
                                @RequestParam(defaultValue = "10") int size,
                                @RequestParam(defaultValue = "") String search,
                                @RequestParam(defaultValue = "") String roleFilter,
                                Model model) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<User> users;
        
        if (!search.isEmpty() || !roleFilter.isEmpty()) {
            users = searchUsers(search, roleFilter, pageable);
        } else {
            users = userRepository.findAll(pageable);
        }
        
        model.addAttribute("users", users);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", users.getTotalPages());
        model.addAttribute("search", search);
        model.addAttribute("roleFilter", roleFilter);
        model.addAttribute("roles", Role.values());
        
        // Statistiques utilisateurs
        model.addAttribute("userStats", getUserStatistics());
        
        return "admin/users/list";
    }

    @GetMapping("/users/add")
    public String addUserForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("roles", Role.values());
        return "admin/users/add";
    }

    @PostMapping("/users/add")
    public String addUser(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            // Vérifier si l'email existe déjà
            if (userRepository.findByEmail(user.getEmail()).isPresent()) {
                redirectAttributes.addFlashAttribute("error", "Un utilisateur avec cet email existe déjà");
                return "redirect:/admin/users/add";
            }
            
            // Encoder le mot de passe
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setCreatedAt(LocalDate.now());
            
            userRepository.save(user);
            redirectAttributes.addFlashAttribute("success", "Utilisateur créé avec succès");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la création de l'utilisateur: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }

    @GetMapping("/users/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            model.addAttribute("user", userOpt.get());
            model.addAttribute("roles", Role.values());
            return "admin/users/edit";
        } else {
            redirectAttributes.addFlashAttribute("error", "Utilisateur introuvable");
            return "redirect:/admin/users";
        }
    }

    @PostMapping("/users/edit/{id}")
    public String editUser(@PathVariable Long id, @ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            Optional<User> existingUserOpt = userRepository.findById(id);
            if (existingUserOpt.isPresent()) {
                User existingUser = existingUserOpt.get();
                
                // Vérifier si le nouvel email n'est pas déjà utilisé par un autre utilisateur
                Optional<User> emailUser = userRepository.findByEmail(user.getEmail());
                if (emailUser.isPresent() && !emailUser.get().getId().equals(id)) {
                    redirectAttributes.addFlashAttribute("error", "Cet email est déjà utilisé par un autre utilisateur");
                    return "redirect:/admin/users/edit/" + id;
                }
                
                existingUser.setFirstName(user.getFirstName());
                existingUser.setLastName(user.getLastName());
                existingUser.setEmail(user.getEmail());
                existingUser.setRole(user.getRole());
                existingUser.setEnabled(user.isEnabled());
                
                // Ne changer le mot de passe que s'il est fourni
                if (user.getPassword() != null && !user.getPassword().trim().isEmpty()) {
                    existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
                }
                
                userRepository.save(existingUser);
                redirectAttributes.addFlashAttribute("success", "Utilisateur modifié avec succès");
            } else {
                redirectAttributes.addFlashAttribute("error", "Utilisateur introuvable");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la modification: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }

    @PostMapping("/users/delete/{id}")
    public String deleteUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isPresent()) {
                userRepository.deleteById(id);
                redirectAttributes.addFlashAttribute("success", "Utilisateur supprimé avec succès");
            } else {
                redirectAttributes.addFlashAttribute("error", "Utilisateur introuvable");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression: " + e.getMessage());
        }
        
        return "redirect:/admin/users";
    }

    @PostMapping("/users/toggle-status/{id}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleUserStatus(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        try {
            Optional<User> userOpt = userRepository.findById(id);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                user.setEnabled(!user.isEnabled());
                userRepository.save(user);
                
                response.put("success", true);
                response.put("enabled", user.isEnabled());
                response.put("message", user.isEnabled() ? "Utilisateur activé" : "Utilisateur désactivé");
            } else {
                response.put("success", false);
                response.put("message", "Utilisateur introuvable");
            }
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Erreur: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    // =========================== RAPPORTS ET ANALYTICS ===========================

    @GetMapping("/reports")
    public String reportsPage(Model model) {
        model.addAttribute("totalRevenue", calculateTotalRevenue());
        model.addAttribute("monthlyRevenue", calculateTotalMonthlyRevenue());
        model.addAttribute("occupancyRate", calculateOccupancyRate());
        model.addAttribute("unpaidCount", getPaiementsEnRetard().size());
        
        // Données pour graphiques avancés
        model.addAttribute("revenueByMonth", getRevenueByMonth());
        model.addAttribute("paymentStatusDistribution", getPaymentStatusDistribution());
        model.addAttribute("unitTypeDistribution", getUnitTypeDistribution());
        model.addAttribute("topPerformingBuildings", getTopPerformingBuildings());
        
        return "admin/reports";
    }

    @GetMapping("/reports/export")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> exportReports(@RequestParam String type,
                                                           @RequestParam(required = false) String startDate,
                                                           @RequestParam(required = false) String endDate) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Générer le rapport selon le type demandé
            switch (type) {
                case "financial":
                    response.put("data", generateFinancialReport(startDate, endDate));
                    break;
                case "occupancy":
                    response.put("data", generateOccupancyReport());
                    break;
                case "users":
                    response.put("data", generateUserReport());
                    break;
                default:
                    response.put("error", "Type de rapport non reconnu");
                    return ResponseEntity.badRequest().body(response);
            }
            
            response.put("success", true);
            response.put("generatedAt", LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE));
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Erreur lors de la génération du rapport: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    // =========================== CONFIGURATION SYSTÈME ===========================

    @GetMapping("/settings")
    public String systemSettings(Model model) {
        model.addAttribute("systemInfo", getSystemInfo());
        model.addAttribute("maintenanceMode", false); // TODO: implement actual maintenance mode
        return "admin/settings";
    }

    @PostMapping("/settings/maintenance")
    @ResponseBody
    public ResponseEntity<Map<String, String>> toggleMaintenanceMode(@RequestParam boolean enabled) {
        Map<String, String> response = new HashMap<>();
        try {
            // TODO: Implement actual maintenance mode toggle
            response.put("success", "true");
            response.put("message", enabled ? "Mode maintenance activé" : "Mode maintenance désactivé");
        } catch (Exception e) {
            response.put("success", "false");
            response.put("message", "Erreur: " + e.getMessage());
        }
        
        return ResponseEntity.ok(response);
    }

    // =========================== MÉTHODES UTILITAIRES ===========================

    private Page<User> searchUsers(String search, String roleFilter, Pageable pageable) {
        if (!search.isEmpty() && !roleFilter.isEmpty()) {
            Role role = Role.valueOf(roleFilter);
            return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseAndRole(
                search, search, search, role, pageable);
        } else if (!search.isEmpty()) {
            return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                search, search, search, pageable);
        } else if (!roleFilter.isEmpty()) {
            Role role = Role.valueOf(roleFilter);
            return userRepository.findByRole(role, pageable);
        }
        return userRepository.findAll(pageable);
    }

    private Map<String, Long> getUserStatistics() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", userRepository.count());
        stats.put("admin", userRepository.countByRole(Role.ADMIN));
        stats.put("owner", userRepository.countByRole(Role.OWNER));
        stats.put("tenant", userRepository.countByRole(Role.TENANT));
        stats.put("active", userRepository.countByEnabled(true));
        stats.put("inactive", userRepository.countByEnabled(false));
        return stats;
    }

    private double calculateTotalRevenue() {
        return contratService.findAll().stream()
            .flatMap(c -> c.getPaiements().stream())
            .filter(p -> "paye".equals(p.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();
    }

    private double calculateTotalMonthlyRevenue() {
        LocalDate now = LocalDate.now();
        return contratService.findAll().stream()
            .filter(c -> c.getDateFin().isAfter(now))
            .mapToDouble(Contrat::getMontant)
            .sum();
    }

    private double calculateOccupancyRate() {
        long totalUnits = uniteLocationService.findAll().size();
        long occupiedUnits = uniteLocationService.findAll().stream()
            .filter(u -> "occupe".equals(u.getStatut()))
            .count();
        return totalUnits > 0 ? (occupiedUnits * 100.0) / totalUnits : 0;
    }

    private List<Paiement> getPaiementsEnRetard() {
        return paiementService.findAll().stream()
            .filter(p -> "en_retard".equals(p.getStatut()))
            .limit(10)
            .collect(Collectors.toList());
    }

    private List<Contrat> getContratsExpirantBientot() {
        LocalDate in30Days = LocalDate.now().plusDays(30);
        return contratService.findAll().stream()
            .filter(c -> c.getDateFin().isBefore(in30Days) && c.getDateFin().isAfter(LocalDate.now()))
            .limit(10)
            .collect(Collectors.toList());
    }

    private List<Map<String, Object>> getRevenuesPerMonth() {
        // TODO: Implement actual monthly revenue calculation
        List<Map<String, Object>> data = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            Map<String, Object> month = new HashMap<>();
            month.put("month", i);
            month.put("revenue", Math.random() * 1000000); // Placeholder
            data.add(month);
        }
        return data;
    }

    private Map<String, Long> getOccupationByType() {
        // TODO: Implement actual occupation by type calculation
        Map<String, Long> data = new HashMap<>();
        data.put("Studio", 25L);
        data.put("1 Chambre", 45L);
        data.put("2 Chambres", 30L);
        data.put("3 Chambres", 15L);
        return data;
    }

    private List<Map<String, Object>> getActivitesRecentes() {
        // TODO: Implement actual recent activities
        List<Map<String, Object>> activities = new ArrayList<>();
        // Placeholder data
        return activities;
    }

    private List<Map<String, Object>> getRevenueByMonth() {
        // TODO: Implement actual revenue by month
        return new ArrayList<>();
    }

    private Map<String, Long> getPaymentStatusDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        List<Paiement> paiements = paiementService.findAll();
        
        distribution.put("paye", paiements.stream()
            .filter(p -> "paye".equals(p.getStatut()))
            .count());
        distribution.put("en_attente", paiements.stream()
            .filter(p -> "en_attente".equals(p.getStatut()))
            .count());
        distribution.put("en_retard", paiements.stream()
            .filter(p -> "en_retard".equals(p.getStatut()))
            .count());
            
        return distribution;
    }

    private Map<String, Long> getUnitTypeDistribution() {
        // TODO: Implement actual unit type distribution
        Map<String, Long> distribution = new HashMap<>();
        distribution.put("Studio", 25L);
        distribution.put("1 Chambre", 45L);
        distribution.put("2 Chambres", 30L);
        distribution.put("3+ Chambres", 15L);
        return distribution;
    }

    private List<Map<String, Object>> getTopPerformingBuildings() {
        // TODO: Implement actual top performing buildings calculation
        return new ArrayList<>();
    }

    private Map<String, Object> generateFinancialReport(String startDate, String endDate) {
        Map<String, Object> report = new HashMap<>();
        // TODO: Implement financial report generation
        report.put("totalRevenue", calculateTotalRevenue());
        report.put("monthlyRevenue", calculateTotalMonthlyRevenue());
        report.put("period", startDate + " to " + endDate);
        return report;
    }

    private Map<String, Object> generateOccupancyReport() {
        Map<String, Object> report = new HashMap<>();
        report.put("occupancyRate", calculateOccupancyRate());
        report.put("totalUnits", uniteLocationService.findAll().size());
        report.put("occupiedUnits", uniteLocationService.findAll().stream()
            .filter(u -> "occupe".equals(u.getStatut()))
            .count());
        return report;
    }

    private Map<String, Object> generateUserReport() {
        Map<String, Object> report = new HashMap<>();
        report.put("userStatistics", getUserStatistics());
        report.put("totalUsers", userRepository.count());
        return report;
    }

    private Map<String, Object> getSystemInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("version", "1.0.0");
        info.put("javaVersion", System.getProperty("java.version"));
        info.put("osName", System.getProperty("os.name"));
        info.put("freeMemory", Runtime.getRuntime().freeMemory());
        info.put("totalMemory", Runtime.getRuntime().totalMemory());
        return info;
    }
}