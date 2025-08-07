package org.example.controller;

import org.example.model.Locataire;
import org.example.service.LocataireService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/locataires")
public class LocataireController {
    private final LocataireService service;

    public LocataireController(LocataireService service) {
        this.service = service;
    }

    @GetMapping
    public List<Locataire> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Locataire> one(@PathVariable Long id) {
        Locataire locataire = service.findById(id);
        return locataire != null ? ResponseEntity.ok(locataire) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Locataire create(@RequestBody Locataire locataire) {
        return service.save(locataire);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Locataire> update(@PathVariable Long id, @RequestBody Locataire locataire) {
        Locataire existing = service.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        locataire.setId(id);
        return ResponseEntity.ok(service.save(locataire));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
