package org.example.service;

import org.example.model.Locataire;

import java.util.List;
import java.util.Optional;

public interface LocataireService {
    List<Locataire> findAll();
    Locataire findById(Long id);
    Optional<Locataire> findByEmailOpt(String email);
    Locataire findByEmail(String email);
    Locataire save(Locataire locataire);
    void delete(Long id);
}
