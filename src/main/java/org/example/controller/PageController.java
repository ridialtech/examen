package org.example.controller;

import org.example.model.UniteLocation;
import org.example.service.ContratService;
import org.example.service.ImmeubleService;
import org.example.service.LocataireService;
import org.example.service.PaiementService;
import org.example.service.UniteLocationService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class PageController {
    private final ImmeubleService immeubleService;
    private final UniteLocationService uniteLocationService;
    private final LocataireService locataireService;
    private final ContratService contratService;
    private final PaiementService paiementService;

    public PageController(ImmeubleService immeubleService,
                          UniteLocationService uniteLocationService,
                          LocataireService locataireService,
                          ContratService contratService,
                          PaiementService paiementService) {
        this.immeubleService = immeubleService;
        this.uniteLocationService = uniteLocationService;
        this.locataireService = locataireService;
        this.contratService = contratService;
        this.paiementService = paiementService;

    }

    @GetMapping("/")
    public String landing(Model model) {
        // Statistiques générales
        model.addAttribute("totalImmeubles", immeubleService.findAll().size());
        model.addAttribute("totalUnites", uniteLocationService.findAll().size());
        
        // Unités disponibles à la location (statut = "disponible")
        List<UniteLocation> unitesDisponibles = uniteLocationService.search(null, null, null, null, "disponible");
        model.addAttribute("unitesDisponibles", unitesDisponibles.size());
        model.addAttribute("unitesALouer", unitesDisponibles.stream().limit(6).toList()); // Afficher les 6 premières
        
        // Immeubles récents (3 premiers)
        model.addAttribute("immeubles", immeubleService.findAll(PageRequest.of(0, 3)).getContent());
        
        return "landing";
    }

    @GetMapping("/accueil")
    public String accueil() {
        return "index";
    }

    @GetMapping("/dashboard-stats")
    public String dashboardStats(Model model) {
        // Statistiques pour le dashboard
        model.addAttribute("totalImmeubles", immeubleService.findAll().size());
        model.addAttribute("totalUnites", uniteLocationService.findAll().size());
        model.addAttribute("totalLocataires", locataireService.findAll().size());
        model.addAttribute("totalContrats", contratService.findAll().size());
        
        // Listes récentes
        model.addAttribute("recentImmeubles", immeubleService.findAll(PageRequest.of(0, 3)).getContent());
        model.addAttribute("recentUnites", uniteLocationService.findAll().stream().limit(3).toList());
        model.addAttribute("recentPaiements", paiementService.findAll().stream().limit(5).toList());
        
        return "dashboard";
    }


    @GetMapping("/unites")
    public String unites(Model model) {
        model.addAttribute("unites", uniteLocationService.findAll());
        return "unites";
    }

    @GetMapping("/locataires")
    public String locataires(Model model) {
        model.addAttribute("locataires", locataireService.findAll());
        return "locataires";
    }

    @GetMapping("/contrats")
    public String contrats(Model model) {
        model.addAttribute("contrats", contratService.findAll());
        return "contrats";
    }

    @GetMapping("/paiements")
    public String paiements(Model model) {
        model.addAttribute("paiements", paiementService.findAll());
        return "paiements";
    }

}
