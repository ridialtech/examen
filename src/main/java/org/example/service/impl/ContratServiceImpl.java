package org.example.service.impl;

import org.example.model.Contrat;
import org.example.repository.ContratRepository;
import org.example.service.ContratService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ContratServiceImpl implements ContratService {
    private final ContratRepository repository;

    public ContratServiceImpl(ContratRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Contrat> findAll() {
        return repository.findAll();
    }

    @Override
    public Contrat findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Contrat save(Contrat contrat) {
        return repository.save(contrat);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
