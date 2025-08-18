package org.example.service.impl;

import org.example.model.UniteLocation;
import org.example.repository.UniteLocationRepository;
import org.example.service.UniteLocationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UniteLocationServiceImpl implements UniteLocationService {
    private final UniteLocationRepository repository;

    public UniteLocationServiceImpl(UniteLocationRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<UniteLocation> findAll() {
        return repository.findAll();
    }

    @Override
    public UniteLocation findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public UniteLocation save(UniteLocation unite) {
        return repository.save(unite);
    }

    @Override
    public void delete(Long id) {
        repository.deleteById(id);
    }

    @Override
    public List<UniteLocation> search(Double minLoyer, Double maxLoyer, Integer pieces, String adresse, String statut) {
        List<UniteLocation> results = repository.search(minLoyer, maxLoyer, pieces, statut);
        if (adresse != null && !adresse.isBlank()) {
            String lowerAdresse = adresse.toLowerCase();
            results = results.stream()
                    .filter(u -> u.getImmeuble() != null &&
                                 u.getImmeuble().getAdresse() != null &&
                                 u.getImmeuble().getAdresse().toLowerCase().contains(lowerAdresse))
                    .toList();
        }
        return results;
    }
}
