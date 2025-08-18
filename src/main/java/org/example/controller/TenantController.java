package org.example.controller;

import org.example.model.*;
import org.example.service.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/tenant")
@PreAuthorize("hasRole('TENANT')")
public class TenantController {

    private final ContratService contratService;
    private final PaiementService paiementService;
    private final LocataireService locataireService;
    private final UniteLocationService uniteLocationService;

    public TenantController(ContratService contratService,
                           PaiementService paiementService,
                           LocataireService locataireService,
                           UniteLocationService uniteLocationService) {
        this.contratService = contratService;
        this.paiementService = paiementService;
        this.locataireService = locataireService;
        this.uniteLocationService = uniteLocationService;
    }

    @GetMapping("/dashboard")
    public String tenantDashboard(Model model, Authentication auth) {
        String userEmail = auth.getName();
        
        // Trouver le locataire correspondant à l'utilisateur connecté
        Locataire locataire = locataireService.findByEmail(userEmail);
        
        if (locataire == null) {
            model.addAttribute("errorMessage", "Profil locataire non trouvé. Contactez l'administration.");
            return "error";
        }

        // Récupérer les contrats du locataire
        List<Contrat> contrats = contratService.findByLocataire(locataire);
        model.addAttribute("contrats", contrats);
        
        // Contrat actuel (le plus récent et actif)
        Contrat contratActuel = contrats.stream()
            .filter(c -> c.getDateFin().isAfter(LocalDate.now()))
            .findFirst()
            .orElse(null);
        
        model.addAttribute("contratActuel", contratActuel);
        
        if (contratActuel != null) {
            // Récupérer les paiements du contrat actuel
            List<Paiement> paiements = paiementService.findByContrat(contratActuel);
            model.addAttribute("paiements", paiements);
            
            // Paiements en retard
            List<Paiement> paiementsEnRetard = paiements.stream()
                .filter(p -> "en_attente".equals(p.getStatut()) && 
                           p.getDatePaiement() != null && 
                           p.getDatePaiement().isBefore(LocalDate.now()))
                .collect(Collectors.toList());
            model.addAttribute("paiementsEnRetard", paiementsEnRetard);
            
            // Prochain paiement
            Paiement prochainPaiement = paiements.stream()
                .filter(p -> "en_attente".equals(p.getStatut()))
                .findFirst()
                .orElse(null);
            model.addAttribute("prochainPaiement", prochainPaiement);
            
            // Calculer quelques statistiques
            double totalPaye = paiements.stream()
                .filter(p -> "payé".equals(p.getStatut()))
                .mapToDouble(Paiement::getMontant)
                .sum();
            model.addAttribute("totalPaye", totalPaye);
            
            long joursRestants = LocalDate.now().until(contratActuel.getDateFin()).getDays();
            model.addAttribute("joursRestants", joursRestants);
        }
        
        model.addAttribute("locataire", locataire);
        return "tenant/dashboard";
    }

    @GetMapping("/payments")
    public String viewPayments(Model model, Authentication auth) {
        String userEmail = auth.getName();
        Locataire locataire = locataireService.findByEmail(userEmail);
        
        if (locataire == null) {
            model.addAttribute("errorMessage", "Profil locataire non trouvé.");
            return "error";
        }

        List<Contrat> contrats = contratService.findByLocataire(locataire);
        List<Paiement> tousLesPaiements = contrats.stream()
            .flatMap(c -> paiementService.findByContrat(c).stream())
            .sorted((p1, p2) -> {
                if (p1.getDatePaiement() == null && p2.getDatePaiement() == null) return 0;
                if (p1.getDatePaiement() == null) return 1;
                if (p2.getDatePaiement() == null) return -1;
                return p2.getDatePaiement().compareTo(p1.getDatePaiement());
            })
            .collect(Collectors.toList());
        
        model.addAttribute("paiements", tousLesPaiements);
        model.addAttribute("locataire", locataire);
        return "tenant/payments";
    }

    @GetMapping("/contract")
    public String viewContract(Model model, Authentication auth) {
        String userEmail = auth.getName();
        Locataire locataire = locataireService.findByEmail(userEmail);
        
        if (locataire == null) {
            model.addAttribute("errorMessage", "Profil locataire non trouvé.");
            return "error";
        }

        List<Contrat> contrats = contratService.findByLocataire(locataire);
        
        // Contrat actuel
        Contrat contratActuel = contrats.stream()
            .filter(c -> c.getDateFin().isAfter(LocalDate.now()))
            .findFirst()
            .orElse(null);
        
        model.addAttribute("contratActuel", contratActuel);
        model.addAttribute("historiqueContrats", contrats);
        model.addAttribute("locataire", locataire);
        
        if (contratActuel != null) {
            long dureeContrat = contratActuel.getDateDebut().until(contratActuel.getDateFin()).toTotalMonths();
            long tempsEcoule = contratActuel.getDateDebut().until(LocalDate.now()).toTotalMonths();
            
            model.addAttribute("dureeContrat", dureeContrat);
            model.addAttribute("tempsEcoule", Math.max(0, tempsEcoule));
            model.addAttribute("isActif", LocalDate.now().isBefore(contratActuel.getDateFin()) && 
                                       LocalDate.now().isAfter(contratActuel.getDateDebut()));
        }
        
        return "tenant/contract";
    }

    @GetMapping("/maintenance/requests")
    public String viewMaintenanceRequests(Model model, Authentication auth) {
        String userEmail = auth.getName();
        Locataire locataire = locataireService.findByEmail(userEmail);
        
        if (locataire == null) {
            model.addAttribute("errorMessage", "Profil locataire non trouvé.");
            return "error";
        }
        
        // Pour l'instant, on simule les demandes de maintenance
        // Dans une version complète, il faudrait créer un modèle MaintenanceRequest
        model.addAttribute("locataire", locataire);
        return "tenant/maintenance-requests";
    }

    @GetMapping("/profile")
    public String viewProfile(Model model, Authentication auth) {
        String userEmail = auth.getName();
        Locataire locataire = locataireService.findByEmail(userEmail);
        
        if (locataire == null) {
            model.addAttribute("errorMessage", "Profil locataire non trouvé.");
            return "error";
        }
        
        model.addAttribute("locataire", locataire);
        return "tenant/profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute Locataire locataire, 
                               Authentication auth,
                               RedirectAttributes redirectAttributes) {
        String userEmail = auth.getName();
        Locataire existingLocataire = locataireService.findByEmail(userEmail);
        
        if (existingLocataire == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Profil locataire non trouvé.");
            return "redirect:/tenant/profile";
        }
        
        try {
            existingLocataire.setNom(locataire.getNom());
            // L'email ne peut pas être modifié car il est lié à l'authentification
            locataireService.save(existingLocataire);
            
            redirectAttributes.addFlashAttribute("successMessage", "Profil mis à jour avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la mise à jour : " + e.getMessage());
        }
        
        return "redirect:/tenant/profile";
    }
}