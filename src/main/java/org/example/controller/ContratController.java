package org.example.controller;

import org.example.model.Contrat;
import org.example.service.ContratService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/contrats")
public class ContratController {
    private final ContratService service;

    public ContratController(ContratService service) {
        this.service = service;
    }

    @GetMapping
    public List<Contrat> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Contrat> one(@PathVariable Long id) {
        Contrat contrat = service.findById(id);
        return contrat != null ? ResponseEntity.ok(contrat) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Contrat create(@RequestBody Contrat contrat) {
        return service.save(contrat);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Contrat> update(@PathVariable Long id, @RequestBody Contrat contrat) {
        Contrat existing = service.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        contrat.setId(id);
        return ResponseEntity.ok(service.save(contrat));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
