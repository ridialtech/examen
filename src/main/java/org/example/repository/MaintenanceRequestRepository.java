package org.example.repository;

import org.example.model.MaintenanceRequest;
import org.example.model.Immeuble;
import org.example.diti4_examen_java.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {
    
    List<MaintenanceRequest> findByImmeuble(Immeuble immeuble);
    
    List<MaintenanceRequest> findByImmeubleIn(List<Immeuble> immeubles);
    
    List<MaintenanceRequest> findByStatut(MaintenanceRequest.MaintenanceStatus statut);
    
    List<MaintenanceRequest> findByPriorite(MaintenanceRequest.MaintenancePriority priorite);
    
    List<MaintenanceRequest> findByRequestedBy(User user);
    
    @Query("SELECT mr FROM MaintenanceRequest mr WHERE mr.immeuble.owner = :owner")
    List<MaintenanceRequest> findByOwner(@Param("owner") User owner);
    
    @Query("SELECT mr FROM MaintenanceRequest mr WHERE mr.immeuble.owner = :owner AND mr.statut = :statut")
    List<MaintenanceRequest> findByOwnerAndStatut(@Param("owner") User owner, @Param("statut") MaintenanceRequest.MaintenanceStatus statut);
    
    @Query("SELECT mr FROM MaintenanceRequest mr WHERE mr.immeuble.owner = :owner AND mr.priorite = :priorite")
    List<MaintenanceRequest> findByOwnerAndPriorite(@Param("owner") User owner, @Param("priorite") MaintenanceRequest.MaintenancePriority priorite);
    
    @Query("SELECT mr FROM MaintenanceRequest mr WHERE mr.dateScheduled < :date AND mr.statut NOT IN :excludedStatuses")
    List<MaintenanceRequest> findOverdueRequests(@Param("date") LocalDate date, @Param("excludedStatuses") List<MaintenanceRequest.MaintenanceStatus> excludedStatuses);
    
    @Query("SELECT mr FROM MaintenanceRequest mr WHERE mr.immeuble.owner = :owner AND mr.dateScheduled BETWEEN :startDate AND :endDate")
    List<MaintenanceRequest> findByOwnerAndDateRange(@Param("owner") User owner, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(mr) FROM MaintenanceRequest mr WHERE mr.immeuble.owner = :owner AND mr.statut = :statut")
    long countByOwnerAndStatut(@Param("owner") User owner, @Param("statut") MaintenanceRequest.MaintenanceStatus statut);
    
    @Query("SELECT SUM(mr.coutReel) FROM MaintenanceRequest mr WHERE mr.immeuble.owner = :owner AND mr.statut = 'COMPLETED' AND mr.dateCompleted BETWEEN :startDate AND :endDate")
    java.math.BigDecimal getTotalMaintenanceCostsByOwnerAndPeriod(@Param("owner") User owner, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    Page<MaintenanceRequest> findByImmeubleOwner(User owner, Pageable pageable);
}