package org.example.controller;

import org.example.model.Immeuble;
import org.example.service.ImmeubleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/immeubles")
public class ImmeubleController {
    private final ImmeubleService service;

    public ImmeubleController(ImmeubleService service) {
        this.service = service;
    }

    @GetMapping
    public List<Immeuble> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Immeuble> one(@PathVariable Long id) {
        Immeuble immeuble = service.findById(id);
        return immeuble != null ? ResponseEntity.ok(immeuble) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Immeuble create(@RequestBody Immeuble immeuble) {
        return service.save(immeuble);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Immeuble> update(@PathVariable Long id, @RequestBody Immeuble immeuble) {
        Immeuble existing = service.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        immeuble.setId(id);
        return ResponseEntity.ok(service.save(immeuble));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
