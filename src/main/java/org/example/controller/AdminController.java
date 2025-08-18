package org.example.controller;

import org.example.model.Utilisateur;
import org.example.repository.ContratRepository;
import org.example.repository.PaiementRepository;
import org.example.repository.UtilisateurRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final UtilisateurRepository utilisateurRepository;
    private final ContratRepository contratRepository;
    private final PaiementRepository paiementRepository;

    public AdminController(UtilisateurRepository utilisateurRepository, 
                          ContratRepository contratRepository, 
                          PaiementRepository paiementRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.contratRepository = contratRepository;
        this.paiementRepository = paiementRepository;
    }

    @GetMapping("/users")
    public List<Utilisateur> getAllUsers() {
        return utilisateurRepository.findAll();
    }

    @GetMapping("/stats")
    public Map<String, Long> getStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("users", utilisateurRepository.count());
        stats.put("contrats", contratRepository.count());
        stats.put("paiements", paiementRepository.count());
        return stats;
    }
}
