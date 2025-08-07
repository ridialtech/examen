package org.example.service;

import org.example.model.Contrat;

import java.util.List;

public interface ContratService {
    List<Contrat> findAll();
    Contrat findById(Long id);
    Contrat save(Contrat contrat);
    void delete(Long id);
}
