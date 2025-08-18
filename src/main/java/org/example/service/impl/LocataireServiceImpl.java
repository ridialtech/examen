package org.example.service.impl;

import org.example.model.Locataire;
import org.example.repository.LocataireRepository;
import org.example.service.LocataireService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LocataireServiceImpl implements LocataireService {
    private final LocataireRepository repository;

    public LocataireServiceImpl(LocataireRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Locataire> findAll() {
        return repository.findAll();
    }

    @Override
    public Locataire findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public Optional<Locataire> findByEmailOpt(String email) {
        return repository.findByEmail(email);
    }

    @Override
    public Locataire findByEmail(String email) {
        return repository.findByEmail(email).orElse(null);
    }

    @Override
    public Locataire save(Locataire locataire) {
        return repository.save(locataire);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }
}
