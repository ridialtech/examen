package org.example.controller;

import org.example.service.PaiementService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/paiements")
public class PaiementWebController {

    private final PaiementService paiementService;

    public PaiementWebController(PaiementService paiementService) {
        this.paiementService = paiementService;
    }

    @GetMapping("/{id}/marquer-paye")
    public String marquerCommePaye(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            var paiement = paiementService.findById(id);
            if (paiement != null) {
                paiement.setStatut("payé");
                paiementService.save(paiement);
                redirectAttributes.addFlashAttribute("successMessage", 
                    "Le paiement a été marqué comme payé.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Paiement introuvable.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la mise à jour : " + e.getMessage());
        }
        return "redirect:/paiements";
    }

    @GetMapping("/{id}/delete")
    public String deletePaiement(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            var paiement = paiementService.findById(id);
            if (paiement != null) {
                paiementService.delete(id);
                redirectAttributes.addFlashAttribute("successMessage", 
                    "Le paiement a été supprimé avec succès.");
            } else {
                redirectAttributes.addFlashAttribute("errorMessage", "Paiement introuvable.");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la suppression : " + e.getMessage());
        }
        return "redirect:/paiements";
    }
}