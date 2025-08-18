package org.example.service;

import org.example.model.Contrat;
import org.example.model.Locataire;
import org.example.model.UniteLocation;

import java.time.LocalDate;
import java.util.List;

public interface ContratService {
    List<Contrat> findAll();
    Contrat findById(Long id);
    List<Contrat> findByLocataire(Locataire locataire);
    List<Contrat> findByUniteLocation(UniteLocation uniteLocation);
    List<Contrat> findByOwner(Long ownerId);
    List<Contrat> findActiveContractsByOwner(Long ownerId);
    List<Contrat> findExpiringContracts(int daysAhead);
    Contrat findActiveContractByUnite(Long uniteId);
    
    Contrat save(Contrat contrat);
    Contrat creerContrat(Long locataireId, Long uniteId, LocalDate dateDebut, LocalDate dateFin, double montant);
    Contrat renouvellerContrat(Long contratId, int dureeEnMois);
    void resilierContrat(Long contratId);
    void delete(Long id);
    
    boolean isUniteDisponible(Long uniteId);
    boolean isContratActif(Long contratId);
    double calculerRevenuTotal(Long ownerId);
}
