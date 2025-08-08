package org.example.repository;

import org.example.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaiementRepository extends JpaRepository<Paiement, Long> {
    java.util.List<Paiement> findByStatut(String statut);

}
