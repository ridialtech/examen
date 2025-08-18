package org.example.controller;

import org.example.model.Contrat;
import org.example.model.Locataire;
import org.example.model.UniteLocation;
import org.example.service.ContratService;
import org.example.service.LocataireService;
import org.example.service.UniteLocationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/contrats")
public class ContratWebController {

    private final ContratService contratService;
    private final LocataireService locataireService;
    private final UniteLocationService uniteLocationService;

    public ContratWebController(ContratService contratService,
                               LocataireService locataireService,
                               UniteLocationService uniteLocationService) {
        this.contratService = contratService;
        this.locataireService = locataireService;
        this.uniteLocationService = uniteLocationService;
    }

    @GetMapping("/new")
    @PreAuthorize("hasRole('ADMIN')")
    public String showAddForm(@RequestParam(required = false) Long locataireId,
                              @RequestParam(required = false) Long uniteId,
                              Model model) {
        Contrat contrat = new Contrat();
        if (locataireId != null) {
            Locataire locataire = locataireService.findById(locataireId);
            contrat.setLocataire(locataire);
        }
        if (uniteId != null) {
            UniteLocation unite = uniteLocationService.findById(uniteId);
            contrat.setUniteLocation(unite);
        }
        model.addAttribute("contrat", contrat);


        List<Locataire> locataires = locataireService.findAll();
        model.addAttribute("locataires", locataires);

        List<UniteLocation> unitesDisponibles = uniteLocationService.findAll().stream()
            .filter(unite -> "disponible".equals(unite.getStatut()) || (uniteId != null && unite.getId().equals(uniteId)))
            .toList();
        model.addAttribute("unites", unitesDisponibles);

        return "contrats/add";
    }

    @PostMapping("/save")
    @PreAuthorize("hasRole('ADMIN')")
    public String saveContrat(@ModelAttribute Contrat contrat,
                             @RequestParam Long locataireId,
                             @RequestParam Long uniteId,
                             BindingResult result,
                             RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            return "contrats/add";
        }
        
        try {
            // Utiliser la nouvelle méthode du service
            Contrat nouveauContrat = contratService.creerContrat(
                locataireId, 
                uniteId, 
                contrat.getDateDebut(), 
                contrat.getDateFin(), 
                contrat.getMontant()
            );
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Contrat créé avec succès !");
            
            return "redirect:/contrats";
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/contrats/new";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/contrats/new";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la création du contrat : " + e.getMessage());
            return "redirect:/contrats/new";
        }
    }

    @GetMapping("/{id}/view")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'TENANT')")
    public String viewContrat(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Contrat contrat = contratService.findById(id);
        if (contrat == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Contrat non trouvé !");
            return "redirect:/contrats";
        }
        
        model.addAttribute("contrat", contrat);
        
        // Calculer des statistiques du contrat
        if (contrat.getDateDebut() != null && contrat.getDateFin() != null) {
            LocalDate now = LocalDate.now();
            long dureeContrat = contrat.getDateDebut().until(contrat.getDateFin()).toTotalMonths();
            long tempsEcoule = contrat.getDateDebut().until(now).toTotalMonths();
            
            model.addAttribute("dureeContrat", dureeContrat);
            model.addAttribute("tempsEcoule", Math.max(0, tempsEcoule));
            model.addAttribute("isActif", now.isBefore(contrat.getDateFin()) && now.isAfter(contrat.getDateDebut()));
        }
        
        return "contrats/view";
    }

    @GetMapping("/{id}/edit")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Contrat contrat = contratService.findById(id);
        if (contrat == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Contrat non trouvé !");
            return "redirect:/contrats";
        }
        
        model.addAttribute("contrat", contrat);
        
        // Récupérer les locataires disponibles
        List<Locataire> locataires = locataireService.findAll();
        model.addAttribute("locataires", locataires);
        
        // Récupérer les unités disponibles + l'unité actuelle du contrat
        List<UniteLocation> unitesDisponibles = uniteLocationService.findAll().stream()
            .filter(unite -> "disponible".equals(unite.getStatut()) || 
                           (contrat.getUniteLocation() != null && unite.getId().equals(contrat.getUniteLocation().getId())))
            .toList();
        model.addAttribute("unites", unitesDisponibles);
        
        return "contrats/edit";
    }

    @PostMapping("/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public String updateContrat(@PathVariable Long id,
                               @ModelAttribute Contrat contrat,
                               @RequestParam Long locataireId,
                               @RequestParam Long uniteId,
                               BindingResult result,
                               RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            return "contrats/edit";
        }
        
        try {
            Contrat existingContrat = contratService.findById(id);
            if (existingContrat == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Contrat non trouvé !");
                return "redirect:/contrats";
            }
            
            // Récupérer le locataire et l'unité
            Locataire locataire = locataireService.findById(locataireId);
            UniteLocation nouvelleUnite = uniteLocationService.findById(uniteId);
            
            if (locataire == null || nouvelleUnite == null) {
                redirectAttributes.addFlashAttribute("errorMessage", 
                    "Locataire ou unité introuvable !");
                return "redirect:/contrats/" + id + "/edit";
            }
            
            // Si l'unité change, mettre à jour les statuts
            UniteLocation ancienneUnite = existingContrat.getUniteLocation();
            if (ancienneUnite != null && !ancienneUnite.getId().equals(nouvelleUnite.getId())) {
                // Vérifier que la nouvelle unité est disponible
                if (!"disponible".equals(nouvelleUnite.getStatut())) {
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        "Cette unité n'est pas disponible pour la location !");
                    return "redirect:/contrats/" + id + "/edit";
                }
                
                // Libérer l'ancienne unité
                ancienneUnite.setStatut("disponible");
                uniteLocationService.save(ancienneUnite);
                
                // Occuper la nouvelle unité
                nouvelleUnite.setStatut("occupe");
                uniteLocationService.save(nouvelleUnite);
            }
            
            // Mettre à jour le contrat
            contrat.setId(id);
            contrat.setLocataire(locataire);
            contrat.setUniteLocation(nouvelleUnite);
            
            // Validation des dates
            if (contrat.getDateDebut() != null && contrat.getDateFin() != null) {
                if (contrat.getDateFin().isBefore(contrat.getDateDebut())) {
                    redirectAttributes.addFlashAttribute("errorMessage", 
                        "La date de fin doit être postérieure à la date de début !");
                    return "redirect:/contrats/" + id + "/edit";
                }
            }
            
            contratService.save(contrat);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Contrat modifié avec succès !");
            
            return "redirect:/contrats";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la modification : " + e.getMessage());
            return "redirect:/contrats/" + id + "/edit";
        }
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteContrat(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Contrat contrat = contratService.findById(id);
            if (contrat == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Contrat non trouvé !");
                return "redirect:/contrats";
            }
            
            // Libérer l'unité si elle était occupée
            UniteLocation unite = contrat.getUniteLocation();
            if (unite != null) {
                unite.setStatut("disponible");
                uniteLocationService.save(unite);
            }
            
            contratService.delete(id);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Contrat supprimé avec succès !");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la suppression : " + e.getMessage());
        }
        
        return "redirect:/contrats";
    }

    @PostMapping("/{id}/renew")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public String renewContrat(@PathVariable Long id, 
                              @RequestParam int dureeEnMois,
                              RedirectAttributes redirectAttributes) {
        try {
            // Utiliser la nouvelle méthode du service
            Contrat nouveauContrat = contratService.renouvellerContrat(id, dureeEnMois);
            
            redirectAttributes.addFlashAttribute("successMessage", 
                "Contrat renouvelé avec succès pour " + dureeEnMois + " mois !");
            
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors du renouvellement : " + e.getMessage());
        }
        
        return "redirect:/contrats";
    }
}