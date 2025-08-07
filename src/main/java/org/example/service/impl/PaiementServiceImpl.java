package org.example.service.impl;

import org.example.model.Paiement;
import org.example.repository.PaiementRepository;
import org.example.service.PaiementService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaiementServiceImpl implements PaiementService {
    private final PaiementRepository repository;

    public PaiementServiceImpl(PaiementRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Paiement> findAll() {
        return repository.findAll();
    }

    @Override
    public Paiement findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Paiement save(Paiement paiement) {
        return repository.save(paiement);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
