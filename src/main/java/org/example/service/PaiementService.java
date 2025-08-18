package org.example.service;

import org.example.model.Paiement;
import org.example.model.Contrat;

import java.util.List;

public interface PaiementService {
    List<Paiement> findAll();
    Paiement findById(Long id);
    List<Paiement> findByContratIn(List<Contrat> contrats);
    List<Paiement> findByContrat(Contrat contrat);
    Paiement save(Paiement paiement);
    void delete(Long id);
    byte[] generateReceipt(Long paiementId);
}
