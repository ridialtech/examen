package org.example.repository;

import org.example.model.Contrat;
import org.example.model.Locataire;
import org.example.model.UniteLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContratRepository extends JpaRepository<Contrat, Long> {
    List<Contrat> findByLocataire(Locataire locataire);
    
    List<Contrat> findByUniteLocation(UniteLocation uniteLocation);
    
    @Query("SELECT c FROM Contrat c WHERE c.uniteLocation.id = :uniteId AND c.dateFin > :currentDate")
    Optional<Contrat> findActiveContractByUnite(@Param("uniteId") Long uniteId);
    
    @Query("SELECT c FROM Contrat c WHERE c.dateFin BETWEEN :startDate AND :endDate")
    List<Contrat> findExpiringContracts(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT c FROM Contrat c WHERE c.uniteLocation.immeuble.owner.id = :ownerId")
    List<Contrat> findByOwner(@Param("ownerId") Long ownerId);
    
    @Query("SELECT c FROM Contrat c WHERE c.uniteLocation.immeuble.owner.id = :ownerId AND c.dateFin > :currentDate")
    List<Contrat> findActiveContractsByOwner(@Param("ownerId") Long ownerId, @Param("currentDate") LocalDate currentDate);
}
