package org.example.controller;

import org.example.service.ContratService;
import org.example.service.ImmeubleService;
import org.example.service.LocataireService;
import org.example.service.PaiementService;
import org.example.service.UniteLocationService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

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
    public String dashboard(Model model) {
        model.addAttribute("immeublesCount", immeubleService.findAll().size());
        model.addAttribute("unitesCount", uniteLocationService.findAll().size());
        model.addAttribute("locatairesCount", locataireService.findAll().size());
        model.addAttribute("contratsCount", contratService.findAll().size());
        model.addAttribute("paiementsCount", paiementService.findAll().size());
        return "dashboard";
    }

    @GetMapping("/immeubles")
    public String immeubles(Model model) {
        model.addAttribute("immeubles", immeubleService.findAll(PageRequest.of(0, 20)).getContent());
        return "immeubles";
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
