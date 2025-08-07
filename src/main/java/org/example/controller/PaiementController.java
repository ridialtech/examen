package org.example.controller;

import org.example.model.Paiement;
import org.example.service.PaiementService;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/paiements")
public class PaiementController {
    private final PaiementService service;

    public PaiementController(PaiementService service) {
        this.service = service;
    }

    @GetMapping
    public List<Paiement> all() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Paiement> one(@PathVariable Long id) {
        Paiement paiement = service.findById(id);
        return paiement != null ? ResponseEntity.ok(paiement) : ResponseEntity.notFound().build();
    }

    @PostMapping
    public Paiement create(@RequestBody Paiement paiement) {
        return service.save(paiement);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Paiement> update(@PathVariable Long id, @RequestBody Paiement paiement) {
        Paiement existing = service.findById(id);
        if (existing == null) {
            return ResponseEntity.notFound().build();
        }
        paiement.setId(id);
        return ResponseEntity.ok(service.save(paiement));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/receipt")
    public ResponseEntity<byte[]> receipt(@PathVariable Long id) {
        byte[] pdf = service.generateReceipt(id);
        if (pdf == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=recu-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
