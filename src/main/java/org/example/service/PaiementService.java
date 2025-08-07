package org.example.service;

import org.example.model.Paiement;

import java.util.List;

public interface PaiementService {
    List<Paiement> findAll();
    Paiement findById(Long id);
    Paiement save(Paiement paiement);
    void delete(Long id);
    byte[] generateReceipt(Long paiementId);

}
