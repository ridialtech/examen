package org.example.service;

import org.example.model.Locataire;

import java.util.List;

public interface LocataireService {
    List<Locataire> findAll();
    Locataire findById(Long id);
    Locataire findByEmail(String email);
    Locataire save(Locataire locataire);
    void delete(Long id);
}
