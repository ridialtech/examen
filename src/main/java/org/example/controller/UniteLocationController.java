package org.example.controller;

import org.example.model.UniteLocation;
import org.example.service.UniteLocationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/unites")
public class UniteLocationController {
    private final UniteLocationService service;

    public UniteLocationController(UniteLocationService service) {
        this.service = service;
    }

    @GetMapping
    public List<UniteLocation> all() {
        return service.findAll();
    }

    @GetMapping("/search")
    public List<UniteLocation> search(@RequestParam(required = false) Double minLoyer,
                                      @RequestParam(required = false) Double maxLoyer,
                                      @RequestParam(required = false) Integer pieces,
                                      @RequestParam(required = false) String adresse,
                                      @RequestParam(required = false) String statut) {
        return service.search(minLoyer, maxLoyer, pieces, adresse, statut);
    }


    @GetMapping("/{id}")
    public ResponseEntity<UniteLocation> one(@PathVariable Long id) {
        UniteLocation unite = service.findById(id);
        return unite != null ? ResponseEntity.ok(unite) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public UniteLocation create(@RequestBody UniteLocation unite) {
        return service.save(unite);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UniteLocation> update(@PathVariable Long id, @RequestBody UniteLocation unite) {
        UniteLocation existing = service.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        unite.setId(id);
        return ResponseEntity.ok(service.save(unite));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
