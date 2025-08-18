package org.example.repository;

import org.example.model.Contrat;
import org.example.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    List<Paiement> findByStatut(String statut);
    List<Paiement> findByContratIn(List<Contrat> contrats);
    List<Paiement> findByContrat(Contrat contrat);
}
