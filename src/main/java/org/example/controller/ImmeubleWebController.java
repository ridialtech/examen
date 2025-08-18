package org.example.controller;

import org.example.model.Immeuble;
import org.example.service.ImmeubleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Arrays;
import java.util.List;

@Controller
@RequestMapping("/immeubles")
public class ImmeubleWebController {
    
    private final ImmeubleService immeubleService;
    
    public ImmeubleWebController(ImmeubleService immeubleService) {
        this.immeubleService = immeubleService;
    }
    
    @GetMapping
    public String listImmeubles(Model model) {
        List<Immeuble> immeubles = immeubleService.findAll();
        model.addAttribute("immeubles", immeubles);
        return "immeubles/list";
    }
    
    @GetMapping("/new")
    public String showAddForm(Model model) {
        model.addAttribute("immeuble", new Immeuble());
        return "immeubles/add";
    }
    
    @PostMapping("/save")
    public String saveImmeuble(@ModelAttribute Immeuble immeuble, 
                              @RequestParam(value = "equipements", required = false) String[] equipements,
                              @RequestParam(value = "quartier", required = false) String quartier,
                              BindingResult result,
                              RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            return "immeubles/add";
        }
        
        try {
            // Combiner quartier avec adresse si fourni
            if (quartier != null && !quartier.isEmpty()) {
                String adresseComplete = immeuble.getAdresse();
                if (!adresseComplete.toLowerCase().contains(quartier.toLowerCase())) {
                    immeuble.setAdresse(adresseComplete + ", " + quartier + ", Dakar, Sénégal");
                }
            }
            
            // Ajouter les équipements sélectionnés
            if (equipements != null && equipements.length > 0) {
                immeuble.setEquipements(Arrays.asList(equipements));
            }
            
            immeubleService.save(immeuble);
            redirectAttributes.addFlashAttribute("successMessage", 
                "L'immeuble '" + immeuble.getNom() + "' a été ajouté avec succès !");
            
            return "redirect:/immeubles";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de l'ajout de l'immeuble : " + e.getMessage());
            return "redirect:/immeubles/new";
        }
    }
    
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Immeuble immeuble = immeubleService.findById(id);
        if (immeuble == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Immeuble non trouvé !");
            return "redirect:/immeubles";
        }
        model.addAttribute("immeuble", immeuble);
        return "immeubles/edit";
    }
    
    @PostMapping("/{id}/update")
    public String updateImmeuble(@PathVariable Long id, 
                                @ModelAttribute Immeuble immeuble,
                                @RequestParam(value = "equipements", required = false) String[] equipements,
                                @RequestParam(value = "quartier", required = false) String quartier,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        
        if (result.hasErrors()) {
            return "immeubles/edit";
        }
        
        try {
            immeuble.setId(id);
            
            // Combiner quartier avec adresse si fourni
            if (quartier != null && !quartier.isEmpty()) {
                String adresseComplete = immeuble.getAdresse();
                if (!adresseComplete.toLowerCase().contains(quartier.toLowerCase())) {
                    immeuble.setAdresse(adresseComplete + ", " + quartier + ", Dakar, Sénégal");
                }
            }
            
            // Ajouter les équipements sélectionnés
            if (equipements != null && equipements.length > 0) {
                immeuble.setEquipements(Arrays.asList(equipements));
            }
            
            immeubleService.save(immeuble);
            redirectAttributes.addFlashAttribute("successMessage", 
                "L'immeuble '" + immeuble.getNom() + "' a été modifié avec succès !");
            
            return "redirect:/immeubles";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la modification : " + e.getMessage());
            return "redirect:/immeubles/" + id + "/edit";
        }
    }
    
    @GetMapping("/{id}/view")
    public String viewImmeuble(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Immeuble immeuble = immeubleService.findById(id);
        if (immeuble == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "Immeuble non trouvé !");
            return "redirect:/immeubles";
        }
        model.addAttribute("immeuble", immeuble);
        return "immeubles/view";
    }
    
    @PostMapping("/{id}/delete")
    public String deleteImmeuble(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            Immeuble immeuble = immeubleService.findById(id);
            if (immeuble == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Immeuble non trouvé !");
                return "redirect:/immeubles";
            }
            
            immeubleService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "L'immeuble '" + immeuble.getNom() + "' a été supprimé avec succès !");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Impossible de supprimer l'immeuble : " + e.getMessage());
        }
        
        return "redirect:/immeubles";
    }
    
}