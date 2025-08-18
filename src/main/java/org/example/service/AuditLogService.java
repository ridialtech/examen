package org.example.service;

import org.example.model.AuditLog;
import org.example.repository.AuditLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class AuditLogService {

    @Autowired
    private AuditLogRepository auditLogRepository;

    // ======================= LOGGING METHODS =======================

    public void logUserAction(String action, String entityType, String entityId, String details) {
        logUserAction(action, entityType, entityId, details, AuditLog.AuditLevel.INFO);
    }

    public void logUserAction(String action, String entityType, String entityId, String details, AuditLog.AuditLevel level) {
        String username = getCurrentUsername();
        AuditLog log = new AuditLog(username, action, entityType, entityId, details, level);
        auditLogRepository.save(log);
    }

    public void logUserActionWithRequest(String action, String entityType, String entityId, String details, 
                                       HttpServletRequest request) {
        logUserActionWithRequest(action, entityType, entityId, details, AuditLog.AuditLevel.INFO, request);
    }

    public void logUserActionWithRequest(String action, String entityType, String entityId, String details, 
                                       AuditLog.AuditLevel level, HttpServletRequest request) {
        String username = getCurrentUsername();
        AuditLog log = new AuditLog(username, action, entityType, entityId, details, level);
        
        if (request != null) {
            log.setIpAddress(getClientIpAddress(request));
            log.setUserAgent(request.getHeader("User-Agent"));
        }
        
        auditLogRepository.save(log);
    }

    public void logSystemEvent(String action, String details) {
        logSystemEvent(action, details, AuditLog.AuditLevel.INFO);
    }

    public void logSystemEvent(String action, String details, AuditLog.AuditLevel level) {
        AuditLog log = new AuditLog("SYSTEM", action, "SYSTEM", null, details, level);
        auditLogRepository.save(log);
    }

    public void logError(String action, String entityType, String entityId, String errorDetails) {
        logUserAction(action, entityType, entityId, "ERROR: " + errorDetails, AuditLog.AuditLevel.ERROR);
    }

    public void logCritical(String action, String entityType, String entityId, String criticalDetails) {
        logUserAction(action, entityType, entityId, "CRITICAL: " + criticalDetails, AuditLog.AuditLevel.CRITICAL);
    }

    // ======================= RETRIEVAL METHODS =======================

    public Page<AuditLog> getAllLogs(Pageable pageable) {
        return auditLogRepository.findAll(pageable);
    }

    public Page<AuditLog> getLogsByUsername(String username, Pageable pageable) {
        return auditLogRepository.findByUsernameOrderByTimestampDesc(username, pageable);
    }

    public Page<AuditLog> getLogsByAction(String action, Pageable pageable) {
        return auditLogRepository.findByActionOrderByTimestampDesc(action, pageable);
    }

    public Page<AuditLog> getLogsByEntityType(String entityType, Pageable pageable) {
        return auditLogRepository.findByEntityTypeOrderByTimestampDesc(entityType, pageable);
    }

    public List<AuditLog> getLogsByEntity(String entityType, String entityId) {
        return auditLogRepository.findByEntityTypeAndEntityIdOrderByTimestampDesc(entityType, entityId);
    }

    public Page<AuditLog> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return auditLogRepository.findByTimestampBetween(startDate, endDate, pageable);
    }

    public Page<AuditLog> getLogsByLevel(AuditLog.AuditLevel level, Pageable pageable) {
        return auditLogRepository.findByLevelOrderByTimestampDesc(level, pageable);
    }

    public List<AuditLog> getRecentActivities() {
        return auditLogRepository.findTop20ByOrderByTimestampDesc();
    }

    public Page<AuditLog> searchLogs(String search, Pageable pageable) {
        return auditLogRepository.searchLogs(search, pageable);
    }

    public Page<AuditLog> getCriticalLogs(Pageable pageable) {
        return auditLogRepository.findCriticalLogs(pageable);
    }

    // ======================= STATISTICS METHODS =======================

    public Map<String, Object> getAuditStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        LocalDateTime last24Hours = LocalDateTime.now().minusHours(24);
        LocalDateTime lastWeek = LocalDateTime.now().minusWeeks(1);
        LocalDateTime lastMonth = LocalDateTime.now().minusMonths(1);
        
        stats.put("totalLogs", auditLogRepository.count());
        stats.put("logsLast24Hours", auditLogRepository.countLogsSince(last24Hours));
        stats.put("logsLastWeek", auditLogRepository.countLogsSince(lastWeek));
        stats.put("logsLastMonth", auditLogRepository.countLogsSince(lastMonth));
        
        // Action statistics
        List<Object[]> actionStats = auditLogRepository.getActionStatisticsSince(lastWeek);
        Map<String, Long> actionMap = actionStats.stream()
            .collect(Collectors.toMap(
                row -> (String) row[0],
                row -> (Long) row[1]
            ));
        stats.put("actionStatistics", actionMap);
        
        // Top users activity
        List<Object[]> userStats = auditLogRepository.getTopUserActivitySince(lastWeek);
        List<Map<String, Object>> topUsers = userStats.stream()
            .limit(10)
            .map(row -> {
                Map<String, Object> user = new HashMap<>();
                user.put("username", row[0]);
                user.put("actionCount", row[1]);
                return user;
            })
            .collect(Collectors.toList());
        stats.put("topActiveUsers", topUsers);
        
        return stats;
    }

    public Map<String, Long> getLogLevelDistribution() {
        Map<String, Long> distribution = new HashMap<>();
        for (AuditLog.AuditLevel level : AuditLog.AuditLevel.values()) {
            long count = auditLogRepository.findByLevelOrderByTimestampDesc(level, PageRequest.of(0, 1)).getTotalElements();
            distribution.put(level.name(), count);
        }
        return distribution;
    }

    public List<Map<String, Object>> getDailyActivityChart(int days) {
        List<Map<String, Object>> chartData = new ArrayList<>();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDateTime startOfDay = LocalDateTime.now().minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime endOfDay = startOfDay.withHour(23).withMinute(59).withSecond(59);
            
            long dayCount = auditLogRepository.findByTimestampBetween(startOfDay, endOfDay, PageRequest.of(0, 1)).getTotalElements();
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", startOfDay.toLocalDate().toString());
            dayData.put("count", dayCount);
            chartData.add(dayData);
        }
        
        return chartData;
    }

    // ======================= MAINTENANCE METHODS =======================

    @Transactional
    public void cleanupOldLogs(int daysToKeep) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        auditLogRepository.deleteLogsOlderThan(cutoffDate);
        logSystemEvent("LOG_CLEANUP", "Suppression des logs antérieurs à " + cutoffDate);
    }

    public long getLogCount() {
        return auditLogRepository.count();
    }

    // ======================= UTILITY METHODS =======================

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "ANONYMOUS";
    }

    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddr();
    }

    // ======================= PREDEFINED AUDIT ACTIONS =======================

    public static class AuditActions {
        // User management
        public static final String USER_CREATED = "USER_CREATED";
        public static final String USER_UPDATED = "USER_UPDATED";
        public static final String USER_DELETED = "USER_DELETED";
        public static final String USER_ACTIVATED = "USER_ACTIVATED";
        public static final String USER_DEACTIVATED = "USER_DEACTIVATED";
        public static final String USER_LOGIN = "USER_LOGIN";
        public static final String USER_LOGOUT = "USER_LOGOUT";
        public static final String USER_PASSWORD_CHANGED = "USER_PASSWORD_CHANGED";
        
        // Property management
        public static final String PROPERTY_CREATED = "PROPERTY_CREATED";
        public static final String PROPERTY_UPDATED = "PROPERTY_UPDATED";
        public static final String PROPERTY_DELETED = "PROPERTY_DELETED";
        
        // Contract management
        public static final String CONTRACT_CREATED = "CONTRACT_CREATED";
        public static final String CONTRACT_UPDATED = "CONTRACT_UPDATED";
        public static final String CONTRACT_DELETED = "CONTRACT_DELETED";
        public static final String CONTRACT_SIGNED = "CONTRACT_SIGNED";
        public static final String CONTRACT_TERMINATED = "CONTRACT_TERMINATED";
        
        // Payment management
        public static final String PAYMENT_CREATED = "PAYMENT_CREATED";
        public static final String PAYMENT_UPDATED = "PAYMENT_UPDATED";
        public static final String PAYMENT_PROCESSED = "PAYMENT_PROCESSED";
        public static final String PAYMENT_REFUNDED = "PAYMENT_REFUNDED";
        
        // System events
        public static final String SYSTEM_BACKUP = "SYSTEM_BACKUP";
        public static final String SYSTEM_RESTORE = "SYSTEM_RESTORE";
        public static final String SYSTEM_MAINTENANCE = "SYSTEM_MAINTENANCE";
        public static final String SYSTEM_UPDATE = "SYSTEM_UPDATE";
        public static final String SYSTEM_ERROR = "SYSTEM_ERROR";
        
        // Admin actions
        public static final String ADMIN_REPORT_GENERATED = "ADMIN_REPORT_GENERATED";
        public static final String ADMIN_BULK_OPERATION = "ADMIN_BULK_OPERATION";
        public static final String ADMIN_SETTINGS_CHANGED = "ADMIN_SETTINGS_CHANGED";
        public static final String ADMIN_USER_IMPERSONATION = "ADMIN_USER_IMPERSONATION";
    }

    public static class EntityTypes {
        public static final String USER = "USER";
        public static final String IMMEUBLE = "IMMEUBLE";
        public static final String UNITE_LOCATION = "UNITE_LOCATION";
        public static final String CONTRAT = "CONTRAT";
        public static final String PAIEMENT = "PAIEMENT";
        public static final String LOCATAIRE = "LOCATAIRE";
        public static final String SYSTEM = "SYSTEM";
    }
}