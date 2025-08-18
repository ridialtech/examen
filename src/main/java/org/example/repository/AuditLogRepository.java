package org.example.repository;

import org.example.model.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    // Find by username
    Page<AuditLog> findByUsernameOrderByTimestampDesc(String username, Pageable pageable);

    // Find by action
    Page<AuditLog> findByActionOrderByTimestampDesc(String action, Pageable pageable);

    // Find by entity type
    Page<AuditLog> findByEntityTypeOrderByTimestampDesc(String entityType, Pageable pageable);

    // Find by entity type and entity ID
    List<AuditLog> findByEntityTypeAndEntityIdOrderByTimestampDesc(String entityType, String entityId);

    // Find by date range
    @Query("SELECT a FROM AuditLog a WHERE a.timestamp BETWEEN :startDate AND :endDate ORDER BY a.timestamp DESC")
    Page<AuditLog> findByTimestampBetween(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate, 
                                         Pageable pageable);

    // Find by level
    Page<AuditLog> findByLevelOrderByTimestampDesc(AuditLog.AuditLevel level, Pageable pageable);

    // Recent activities
    List<AuditLog> findTop20ByOrderByTimestampDesc();

    // Statistics queries
    @Query("SELECT COUNT(a) FROM AuditLog a WHERE a.timestamp >= :since")
    long countLogsSince(@Param("since") LocalDateTime since);

    @Query("SELECT a.action, COUNT(a) FROM AuditLog a WHERE a.timestamp >= :since GROUP BY a.action")
    List<Object[]> getActionStatisticsSince(@Param("since") LocalDateTime since);

    @Query("SELECT a.username, COUNT(a) FROM AuditLog a WHERE a.timestamp >= :since GROUP BY a.username ORDER BY COUNT(a) DESC")
    List<Object[]> getTopUserActivitySince(@Param("since") LocalDateTime since);

    // Search functionality
    @Query("SELECT a FROM AuditLog a WHERE " +
           "(LOWER(a.username) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.action) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.entityType) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(a.details) LIKE LOWER(CONCAT('%', :search, '%'))) " +
           "ORDER BY a.timestamp DESC")
    Page<AuditLog> searchLogs(@Param("search") String search, Pageable pageable);

    // Critical logs only
    @Query("SELECT a FROM AuditLog a WHERE a.level IN ('ERROR', 'CRITICAL') ORDER BY a.timestamp DESC")
    Page<AuditLog> findCriticalLogs(Pageable pageable);

    // Delete old logs (for maintenance)
    @Query("DELETE FROM AuditLog a WHERE a.timestamp < :cutoffDate")
    void deleteLogsOlderThan(@Param("cutoffDate") LocalDateTime cutoffDate);
}