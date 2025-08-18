package org.example.repository;

import org.example.model.TenantMessage;
import org.example.diti4_examen_java.model.User;
import org.example.model.Locataire;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TenantMessageRepository extends JpaRepository<TenantMessage, Long> {
    
    /**
     * Trouve tous les messages pour un locataire spécifique
     */
    List<TenantMessage> findByLocataireOrderByCreatedAtDesc(Locataire locataire);
    
    /**
     * Trouve les messages reçus par un utilisateur
     */
    List<TenantMessage> findByRecipientOrderByCreatedAtDesc(User recipient);
    
    /**
     * Trouve les messages envoyés par un utilisateur
     */
    List<TenantMessage> findBySenderOrderByCreatedAtDesc(User sender);
    
    /**
     * Trouve les messages non lus pour un destinataire
     */
    List<TenantMessage> findByRecipientAndStatusOrderByCreatedAtDesc(User recipient, TenantMessage.MessageStatus status);
    
    /**
     * Compte les messages non lus pour un destinataire
     */
    long countByRecipientAndStatus(User recipient, TenantMessage.MessageStatus status);
    
    /**
     * Trouve les messages urgents non lus pour un destinataire
     */
    List<TenantMessage> findByRecipientAndStatusAndPriorityOrderByCreatedAtDesc(
        User recipient, 
        TenantMessage.MessageStatus status, 
        TenantMessage.MessagePriority priority
    );
    
    /**
     * Trouve les messages par catégorie pour un locataire
     */
    List<TenantMessage> findByLocataireAndCategoryOrderByCreatedAtDesc(
        Locataire locataire, 
        TenantMessage.MessageCategory category
    );
    
    /**
     * Trouve les messages entre deux utilisateurs (conversation)
     */
    @Query("SELECT tm FROM TenantMessage tm WHERE " +
           "(tm.sender = :user1 AND tm.recipient = :user2) OR " +
           "(tm.sender = :user2 AND tm.recipient = :user1) " +
           "ORDER BY tm.createdAt ASC")
    List<TenantMessage> findConversationBetweenUsers(@Param("user1") User user1, @Param("user2") User user2);
    
    /**
     * Trouve les messages pour un locataire avec pagination et filtres
     */
    @Query("SELECT tm FROM TenantMessage tm WHERE tm.locataire = :locataire " +
           "AND (:category IS NULL OR tm.category = :category) " +
           "AND (:priority IS NULL OR tm.priority = :priority) " +
           "ORDER BY tm.createdAt DESC")
    List<TenantMessage> findByLocataireWithFilters(
        @Param("locataire") Locataire locataire,
        @Param("category") TenantMessage.MessageCategory category,
        @Param("priority") TenantMessage.MessagePriority priority
    );
}