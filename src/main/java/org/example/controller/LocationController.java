package org.example.controller;

import org.example.model.Contrat;
import org.example.model.Locataire;
import org.example.model.UniteLocation;
import org.example.diti4_examen_java.model.User;
import org.example.diti4_examen_java.model.Role;
import org.example.diti4_examen_java.repository.UserRepository;
import org.example.service.ContratService;
import org.example.service.LocataireService;
import org.example.service.UniteLocationService;
import org.example.service.LocationRequestService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/locations")
public class LocationController {

    private final ContratService contratService;
    private final LocataireService locataireService;
    private final UniteLocationService uniteLocationService;
    private final UserRepository userRepository;
    private final LocationRequestService locationRequestService;

    public LocationController(ContratService contratService,
                             LocataireService locataireService,
                             UniteLocationService uniteLocationService,
                             UserRepository userRepository,
                             LocationRequestService locationRequestService) {
        this.contratService = contratService;
        this.locataireService = locataireService;
        this.uniteLocationService = uniteLocationService;
        this.userRepository = userRepository;
        this.locationRequestService = locationRequestService;
    }

    @GetMapping("/")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'TENANT')")
    public String listLocations(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        Role role = user != null ? user.getRole() : Role.TENANT;

        if (role == Role.ADMIN) {
            // Admin voit tout
            model.addAttribute("contrats", contratService.findAll());
            model.addAttribute("unitesDisponibles", uniteLocationService.search(null, null, null, null, "disponible"));
        } else if (role == Role.OWNER) {
            // Owner voit ses propriétés
            model.addAttribute("contrats", user != null ? contratService.findByOwner(user.getId()) : List.of());
            model.addAttribute("unitesDisponibles", uniteLocationService.findAll().stream()
                .filter(u -> "disponible".equals(u.getStatut()) &&
                           u.getImmeuble() != null &&
                           u.getImmeuble().getOwner() != null &&
                           user != null &&
                           u.getImmeuble().getOwner().getId().equals(user.getId()))
                .toList());
        } else {
            // Tenant voit ses contrats
            Locataire locataire = locataireService.findByEmail(userDetails.getUsername());
            if (locataire != null) {
                model.addAttribute("contrats", contratService.findByLocataire(locataire));
            }
            model.addAttribute("unitesDisponibles", uniteLocationService.search(null, null, null, null, "disponible"));
        }

        model.addAttribute("userRole", role);
        return "locations/index";
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'TENANT')")
    public String searchUnites(@RequestParam(required = false) Double minLoyer,
                              @RequestParam(required = false) Double maxLoyer,
                              @RequestParam(required = false) Integer pieces,
                              @RequestParam(required = false) String adresse,
                              Model model,
                              @AuthenticationPrincipal UserDetails userDetails) {
        
        List<UniteLocation> unites = uniteLocationService.search(minLoyer, maxLoyer, pieces, adresse, "disponible");

        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        Role role = user != null ? user.getRole() : Role.TENANT;

        // Filtrer selon le rôle
        if (role == Role.OWNER && user != null) {
            unites = unites.stream()
                .filter(u -> u.getImmeuble() != null &&
                           u.getImmeuble().getOwner() != null &&
                           u.getImmeuble().getOwner().getId().equals(user.getId()))
                .toList();
        }

        model.addAttribute("unites", unites);
        model.addAttribute("minLoyer", minLoyer);
        model.addAttribute("maxLoyer", maxLoyer);
        model.addAttribute("pieces", pieces);
        model.addAttribute("adresse", adresse);
        model.addAttribute("userRole", role);

        return "locations/search";
    }

    @GetMapping("/unite/{id}/details")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER', 'TENANT')")
    public String detailsUnite(@PathVariable Long id, Model model) {
        UniteLocation unite = uniteLocationService.findById(id);
        if (unite == null) {
            return "redirect:/locations/?error=unite-not-found";
        }
        
        model.addAttribute("unite", unite);
        model.addAttribute("contratActif", contratService.findActiveContractByUnite(id));
        
        return "locations/unite-details";
    }

    @PostMapping("/louer")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public String creerLocation(@RequestParam Long locataireId,
                               @RequestParam Long uniteId,
                               @RequestParam LocalDate dateDebut,
                               @RequestParam LocalDate dateFin,
                               @RequestParam double montant,
                               RedirectAttributes redirectAttributes) {
        
        try {
            Contrat contrat = contratService.creerContrat(locataireId, uniteId, dateDebut, dateFin, montant);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Contrat de location créé avec succès pour l'unité " + contrat.getUniteLocation().getNumero());
            return "redirect:/locations/";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la création du contrat : " + e.getMessage());
            return "redirect:/locations/?error=creation-failed";
        }
    }

    @GetMapping("/unite/{id}/louer")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public String showLocationForm(@PathVariable Long id, Model model, @AuthenticationPrincipal UserDetails userDetails) {
        UniteLocation unite = uniteLocationService.findById(id);
        if (unite == null || !"disponible".equals(unite.getStatut())) {
            return "redirect:/locations/?error=unite-not-available";
        }

        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

        // Vérifier les permissions pour OWNER
        if (user != null && user.getRole() == Role.OWNER &&
            (unite.getImmeuble() == null || unite.getImmeuble().getOwner() == null ||
             !unite.getImmeuble().getOwner().getId().equals(user.getId()))) {
            return "redirect:/locations/?error=access-denied";
        }
        
        model.addAttribute("unite", unite);
        model.addAttribute("locataires", locataireService.findAll());
        
        return "locations/louer";
    }

    @PostMapping("/unite/{id}/demande")
    @PreAuthorize("hasRole('TENANT')")
    public String demanderLocation(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails userDetails,
                                   RedirectAttributes redirectAttributes) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        Locataire locataire = locataireService.findByEmail(userDetails.getUsername());
        UniteLocation unite = uniteLocationService.findById(id);
        if (locataire == null || unite == null || !"disponible".equals(unite.getStatut())) {
            redirectAttributes.addFlashAttribute("errorMessage", "Unité non disponible");
            return "redirect:/locations/";
        }
        locationRequestService.createRequest(locataire.getId(), id);
        redirectAttributes.addFlashAttribute("successMessage", "Demande envoyée à l'administration");
        return "redirect:/locations/";
    }

    @PostMapping("/demande/{id}/approuver")
    @PreAuthorize("hasRole('ADMIN')")
    public String approuverDemande(@PathVariable Long id,
                                   @RequestParam LocalDate dateDebut,
                                   @RequestParam LocalDate dateFin,
                                   @RequestParam double montant,
                                   RedirectAttributes redirectAttributes) {
        try {
            locationRequestService.approveRequest(id, dateDebut, dateFin, montant);
            redirectAttributes.addFlashAttribute("successMessage", "Demande approuvée et contrat créé");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/contrat/{id}/renouveler")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public String renouvellerContrat(@PathVariable Long id,
                                    @RequestParam int dureeEnMois,
                                    RedirectAttributes redirectAttributes,
                                    @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            // Vérifier les permissions
            Contrat contrat = contratService.findById(id);
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

            if (user != null && user.getRole() == Role.OWNER &&
                (contrat.getUniteLocation().getImmeuble().getOwner() == null ||
                 !contrat.getUniteLocation().getImmeuble().getOwner().getId().equals(user.getId()))) {
                redirectAttributes.addFlashAttribute("errorMessage", "Accès refusé");
                return "redirect:/locations/";
            }
            
            Contrat nouveauContrat = contratService.renouvellerContrat(id, dureeEnMois);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Contrat renouvelé avec succès pour " + dureeEnMois + " mois");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors du renouvellement : " + e.getMessage());
        }
        
        return "redirect:/locations/";
    }

    @PostMapping("/contrat/{id}/resilier")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public String resilierContrat(@PathVariable Long id,
                                 RedirectAttributes redirectAttributes,
                                 @AuthenticationPrincipal UserDetails userDetails) {
        
        try {
            // Vérifier les permissions
            Contrat contrat = contratService.findById(id);
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

            if (user != null && user.getRole() == Role.OWNER &&
                (contrat.getUniteLocation().getImmeuble().getOwner() == null ||
                 !contrat.getUniteLocation().getImmeuble().getOwner().getId().equals(user.getId()))) {
                redirectAttributes.addFlashAttribute("errorMessage", "Accès refusé");
                return "redirect:/locations/";
            }
            
            contratService.resilierContrat(id);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Contrat résilié avec succès. L'unité est maintenant disponible.");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", 
                "Erreur lors de la résiliation : " + e.getMessage());
        }
        
        return "redirect:/locations/";
    }

    @GetMapping("/mes-contrats")
    @PreAuthorize("hasRole('TENANT')")
    public String mesContrats(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        Locataire locataire = locataireService.findByEmail(userDetails.getUsername());

        if (locataire != null) {
            List<Contrat> contrats = contratService.findByLocataire(locataire);
            model.addAttribute("contrats", contrats);

            long actifs = contrats.stream()
                .filter(c -> contratService.isContratActif(c.getId()))
                .count();
            model.addAttribute("contratsActifs", actifs);
        }

        return "locations/mes-contrats";
    }

    @GetMapping("/expiration")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    public String contratsExpiration(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);

        List<Contrat> contratsExpirant = contratService.findExpiringContracts(30); // 30 jours

        // Filtrer selon le rôle
        if (user != null && user.getRole() == Role.OWNER) {
            contratsExpirant = contratsExpirant.stream()
                .filter(c -> c.getUniteLocation().getImmeuble().getOwner() != null &&
                           c.getUniteLocation().getImmeuble().getOwner().getId().equals(user.getId()))
                .toList();
        }
        
        model.addAttribute("contratsExpirant", contratsExpirant);
        
        return "locations/expiration";
    }
}