package org.example.repository;

import org.example.model.TenantDocument;
import org.example.model.Locataire;
import org.example.model.Contrat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TenantDocumentRepository extends JpaRepository<TenantDocument, Long> {
    
    /**
     * Trouve tous les documents actifs pour un locataire
     */
    List<TenantDocument> findByLocataireAndIsActiveTrueOrderByUploadedAtDesc(Locataire locataire);
    
    /**
     * Trouve les documents par type pour un locataire
     */
    List<TenantDocument> findByLocataireAndTypeAndIsActiveTrueOrderByUploadedAtDesc(
        Locataire locataire, 
        TenantDocument.DocumentType type
    );
    
    /**
     * Trouve les documents liés à un contrat spécifique
     */
    List<TenantDocument> findByContratAndIsActiveTrueOrderByUploadedAtDesc(Contrat contrat);
    
    /**
     * Trouve les documents qui expirent bientôt
     */
    @Query("SELECT td FROM TenantDocument td WHERE td.locataire = :locataire " +
           "AND td.isActive = true " +
           "AND td.expirationDate IS NOT NULL " +
           "AND td.expirationDate BETWEEN :now AND :futureDate " +
           "ORDER BY td.expirationDate ASC")
    List<TenantDocument> findExpiringDocuments(
        @Param("locataire") Locataire locataire,
        @Param("now") LocalDateTime now,
        @Param("futureDate") LocalDateTime futureDate
    );
    
    /**
     * Trouve les documents expirés pour un locataire
     */
    @Query("SELECT td FROM TenantDocument td WHERE td.locataire = :locataire " +
           "AND td.isActive = true " +
           "AND td.expirationDate IS NOT NULL " +
           "AND td.expirationDate < :now " +
           "ORDER BY td.expirationDate DESC")
    List<TenantDocument> findExpiredDocuments(
        @Param("locataire") Locataire locataire,
        @Param("now") LocalDateTime now
    );
    
    /**
     * Trouve les documents par locataire et type avec filtres avancés
     */
    @Query("SELECT td FROM TenantDocument td WHERE td.locataire = :locataire " +
           "AND td.isActive = true " +
           "AND (:type IS NULL OR td.type = :type) " +
           "AND (:contrat IS NULL OR td.contrat = :contrat) " +
           "ORDER BY td.uploadedAt DESC")
    List<TenantDocument> findByLocataireWithFilters(
        @Param("locataire") Locataire locataire,
        @Param("type") TenantDocument.DocumentType type,
        @Param("contrat") Contrat contrat
    );
    
    /**
     * Compte les documents par type pour un locataire
     */
    long countByLocataireAndTypeAndIsActiveTrue(Locataire locataire, TenantDocument.DocumentType type);
    
    /**
     * Trouve les reçus de paiement pour un locataire
     */
    @Query("SELECT td FROM TenantDocument td WHERE td.locataire = :locataire " +
           "AND td.type = 'PAYMENT_RECEIPT' " +
           "AND td.isActive = true " +
           "ORDER BY td.uploadedAt DESC")
    List<TenantDocument> findPaymentReceipts(@Param("locataire") Locataire locataire);
    
    /**
     * Trouve les documents de bail pour un locataire
     */
    @Query("SELECT td FROM TenantDocument td WHERE td.locataire = :locataire " +
           "AND td.type = 'LEASE_AGREEMENT' " +
           "AND td.isActive = true " +
           "ORDER BY td.uploadedAt DESC")
    List<TenantDocument> findLeaseDocuments(@Param("locataire") Locataire locataire);
}