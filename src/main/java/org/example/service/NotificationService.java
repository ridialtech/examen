package org.example.service;

import org.example.diti4_examen_java.model.User;
import org.example.diti4_examen_java.repository.UserRepository;
import org.example.model.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@Transactional
public class NotificationService {

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ContratService contratService;
    
    @Autowired
    private PaiementService paiementService;
    
    @Autowired
    private AuditLogService auditLogService;
    
    // In-memory storage for real-time notifications (in production, use Redis or database)
    private final Map<String, List<Notification>> userNotifications = new ConcurrentHashMap<>();
    private final Map<String, List<SystemAlert>> systemAlerts = new ConcurrentHashMap<>();

    // ======================= NOTIFICATION TYPES =======================

    public enum NotificationType {
        INFO, SUCCESS, WARNING, ERROR, CRITICAL
    }

    public enum NotificationCategory {
        SYSTEM, USER_ACTIVITY, PAYMENT, CONTRACT, PROPERTY, SECURITY, MAINTENANCE
    }

    // ======================= NOTIFICATION MODEL =======================

    public static class Notification {
        private String id;
        private String title;
        private String message;
        private NotificationType type;
        private NotificationCategory category;
        private LocalDateTime timestamp;
        private boolean read;
        private String actionUrl;
        private Map<String, Object> metadata;

        public Notification(String title, String message, NotificationType type, NotificationCategory category) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.message = message;
            this.type = type;
            this.category = category;
            this.timestamp = LocalDateTime.now();
            this.read = false;
            this.metadata = new HashMap<>();
        }

        // Getters and setters
        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public NotificationType getType() { return type; }
        public NotificationCategory getCategory() { return category; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public boolean isRead() { return read; }
        public void setRead(boolean read) { this.read = read; }
        public String getActionUrl() { return actionUrl; }
        public void setActionUrl(String actionUrl) { this.actionUrl = actionUrl; }
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }

    public static class SystemAlert {
        private String id;
        private String title;
        private String message;
        private NotificationType severity;
        private LocalDateTime timestamp;
        private boolean resolved;
        private String source;
        private Map<String, Object> context;

        public SystemAlert(String title, String message, NotificationType severity, String source) {
            this.id = UUID.randomUUID().toString();
            this.title = title;
            this.message = message;
            this.severity = severity;
            this.source = source;
            this.timestamp = LocalDateTime.now();
            this.resolved = false;
            this.context = new HashMap<>();
        }

        // Getters and setters
        public String getId() { return id; }
        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public NotificationType getSeverity() { return severity; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public boolean isResolved() { return resolved; }
        public void setResolved(boolean resolved) { this.resolved = resolved; }
        public String getSource() { return source; }
        public Map<String, Object> getContext() { return context; }
        public void setContext(Map<String, Object> context) { this.context = context; }
    }

    // ======================= USER NOTIFICATIONS =======================

    public void sendNotificationToUser(String userEmail, String title, String message, 
                                     NotificationType type, NotificationCategory category) {
        Notification notification = new Notification(title, message, type, category);
        
        userNotifications.computeIfAbsent(userEmail, k -> new ArrayList<>()).add(notification);
        
        // Log the notification
        auditLogService.logUserAction(
            AuditLogService.AuditActions.ADMIN_REPORT_GENERATED,
            AuditLogService.EntityTypes.USER,
            userEmail,
            "Notification envoyée: " + title
        );
    }

    public void sendNotificationToUser(String userEmail, String title, String message, 
                                     NotificationType type, NotificationCategory category, String actionUrl) {
        Notification notification = new Notification(title, message, type, category);
        notification.setActionUrl(actionUrl);
        
        userNotifications.computeIfAbsent(userEmail, k -> new ArrayList<>()).add(notification);
    }

    public void sendNotificationToAllAdmins(String title, String message, NotificationType type, NotificationCategory category) {
        sendNotificationToAllAdmins(title, message, type, category, null);
    }
    
    public void sendNotificationToAllAdmins(String title, String message, NotificationType type, NotificationCategory category, String actionUrl) {
        List<User> admins = userRepository.findByRole(org.example.diti4_examen_java.model.Role.ADMIN, 
            org.springframework.data.domain.Pageable.unpaged()).getContent();
        
        for (User admin : admins) {
            sendNotificationToUser(admin.getEmail(), title, message, type, category);
        }
    }

    public void sendNotificationToAllUsers(String title, String message, NotificationType type, NotificationCategory category) {
        List<User> allUsers = userRepository.findAll();
        
        for (User user : allUsers) {
            sendNotificationToUser(user.getEmail(), title, message, type, category);
        }
    }

    public List<Notification> getUserNotifications(String userEmail) {
        return userNotifications.getOrDefault(userEmail, new ArrayList<>())
            .stream()
            .sorted((n1, n2) -> n2.getTimestamp().compareTo(n1.getTimestamp()))
            .collect(Collectors.toList());
    }

    public List<Notification> getUnreadUserNotifications(String userEmail) {
        return getUserNotifications(userEmail)
            .stream()
            .filter(n -> !n.isRead())
            .collect(Collectors.toList());
    }

    public long getUnreadNotificationCount(String userEmail) {
        return getUnreadUserNotifications(userEmail).size();
    }

    public void markNotificationAsRead(String userEmail, String notificationId) {
        List<Notification> notifications = userNotifications.get(userEmail);
        if (notifications != null) {
            notifications.stream()
                .filter(n -> n.getId().equals(notificationId))
                .findFirst()
                .ifPresent(n -> n.setRead(true));
        }
    }

    public void markAllNotificationsAsRead(String userEmail) {
        List<Notification> notifications = userNotifications.get(userEmail);
        if (notifications != null) {
            notifications.forEach(n -> n.setRead(true));
        }
    }

    public void clearUserNotifications(String userEmail) {
        userNotifications.remove(userEmail);
    }

    // ======================= SYSTEM ALERTS =======================

    public void createSystemAlert(String title, String message, NotificationType severity, String source) {
        SystemAlert alert = new SystemAlert(title, message, severity, source);
        
        systemAlerts.computeIfAbsent("GLOBAL", k -> new ArrayList<>()).add(alert);
        
        // Also send to all admins for critical alerts
        if (severity == NotificationType.CRITICAL || severity == NotificationType.ERROR) {
            sendNotificationToAllAdmins(
                "🚨 Alerte Système: " + title,
                message,
                severity,
                NotificationCategory.SYSTEM
            );
        }
        
        // Log the alert
        auditLogService.logSystemEvent(
            "SYSTEM_ALERT_CREATED",
            String.format("Alerte %s créée: %s", severity, title),
            severity == NotificationType.CRITICAL ? AuditLog.AuditLevel.CRITICAL : AuditLog.AuditLevel.WARNING
        );
    }

    public List<SystemAlert> getSystemAlerts() {
        return systemAlerts.getOrDefault("GLOBAL", new ArrayList<>())
            .stream()
            .sorted((a1, a2) -> a2.getTimestamp().compareTo(a1.getTimestamp()))
            .collect(Collectors.toList());
    }

    public List<SystemAlert> getUnresolvedSystemAlerts() {
        return getSystemAlerts()
            .stream()
            .filter(alert -> !alert.isResolved())
            .collect(Collectors.toList());
    }

    public List<SystemAlert> getCriticalSystemAlerts() {
        return getSystemAlerts()
            .stream()
            .filter(alert -> !alert.isResolved() && alert.getSeverity() == NotificationType.CRITICAL)
            .collect(Collectors.toList());
    }

    public void resolveSystemAlert(String alertId) {
        systemAlerts.getOrDefault("GLOBAL", new ArrayList<>())
            .stream()
            .filter(alert -> alert.getId().equals(alertId))
            .findFirst()
            .ifPresent(alert -> alert.setResolved(true));
    }

    // ======================= BUSINESS LOGIC NOTIFICATIONS =======================

    public void notifyNewUserRegistration(User newUser) {
        sendNotificationToAllAdmins(
            "Nouvel Utilisateur Inscrit",
            String.format("Un nouveau compte a été créé pour %s (%s)", 
                newUser.getFullName(), newUser.getEmail()),
            NotificationType.INFO,
            NotificationCategory.USER_ACTIVITY,
            "/admin/users"
        );
    }

    public void notifyContractSigned(Contrat contrat) {
        String title = "Nouveau Contrat Signé";
        String message = String.format("Contrat signé pour l'unité %s avec %s", 
            contrat.getUniteLocation().getNumero() + " - " + contrat.getUniteLocation().getImmeuble().getNom(), 
            contrat.getLocataire().getNom());
        
        // Notify admins
        sendNotificationToAllAdmins(title, message, NotificationType.SUCCESS, NotificationCategory.CONTRACT);
        
        // Notify the tenant
        sendNotificationToUser(
            contrat.getLocataire().getEmail(),
            "Contrat Confirmé",
            "Votre contrat de location a été confirmé et est maintenant actif.",
            NotificationType.SUCCESS,
            NotificationCategory.CONTRACT
        );
    }

    public void notifyPaymentReceived(Paiement paiement) {
        if (paiement.getContrat() != null && paiement.getContrat().getLocataire() != null) {
            sendNotificationToUser(
                paiement.getContrat().getLocataire().getEmail(),
                "Paiement Confirmé",
                String.format("Votre paiement de %,.0f FCFA a été reçu et traité.", paiement.getMontant()),
                NotificationType.SUCCESS,
                NotificationCategory.PAYMENT
            );
        }
    }

    public void notifyPaymentOverdue(Paiement paiement) {
        if (paiement.getContrat() != null && paiement.getContrat().getLocataire() != null) {
            // Notify tenant
            sendNotificationToUser(
                paiement.getContrat().getLocataire().getEmail(),
                "Paiement En Retard",
                String.format("Votre paiement de %,.0f FCFA est en retard. Veuillez effectuer le paiement rapidement.", paiement.getMontant()),
                NotificationType.WARNING,
                NotificationCategory.PAYMENT
            );
            
            // Notify admins
            sendNotificationToAllAdmins(
                "Paiement En Retard Détecté",
                String.format("Paiement en retard: %,.0f FCFA de %s", 
                    paiement.getMontant(), 
                    paiement.getContrat().getLocataire().getNom()),
                NotificationType.WARNING,
                NotificationCategory.PAYMENT,
                "/admin/payments?status=overdue"
            );
        }
    }

    public void notifyContractExpiringSoon(Contrat contrat, int daysUntilExpiry) {
        String title = "Contrat Expirant Bientôt";
        String message = String.format("Le contrat de %s expire dans %d jours (%s)", 
            contrat.getLocataire().getNom(), 
            daysUntilExpiry,
            contrat.getDateFin().toString());
        
        // Notify admins
        sendNotificationToAllAdmins(title, message, NotificationType.WARNING, NotificationCategory.CONTRACT);
        
        // Notify tenant
        sendNotificationToUser(
            contrat.getLocataire().getEmail(),
            "Renouvellement de Contrat",
            String.format("Votre contrat de location expire le %s. Contactez-nous pour le renouvellement.", 
                contrat.getDateFin().toString()),
            NotificationType.INFO,
            NotificationCategory.CONTRACT
        );
    }

    public void notifySystemMaintenance(LocalDateTime maintenanceStart, String duration, String description) {
        String title = "Maintenance Système Programmée";
        String message = String.format("Maintenance prévue le %s pour %s. %s", 
            maintenanceStart.toString(), duration, description);
        
        sendNotificationToAllUsers(title, message, NotificationType.INFO, NotificationCategory.MAINTENANCE);
        
        createSystemAlert(
            "Maintenance Programmée",
            message,
            NotificationType.INFO,
            "SYSTEM_MAINTENANCE"
        );
    }

    public void notifySecurityAlert(String alertType, String details, String userEmail) {
        String title = "Alerte de Sécurité: " + alertType;
        
        // Create system alert
        createSystemAlert(title, details, NotificationType.WARNING, "SECURITY_SYSTEM");
        
        // Notify all admins
        sendNotificationToAllAdmins(
            title,
            details + (userEmail != null ? " (Utilisateur: " + userEmail + ")" : ""),
            NotificationType.WARNING,
            NotificationCategory.SECURITY,
            "/admin/security/alerts"
        );
    }

    // ======================= AUTOMATIC MONITORING =======================

    public void checkForOverduePayments() {
        List<Paiement> allPayments = paiementService.findAll();
        LocalDate today = LocalDate.now();
        
        for (Paiement paiement : allPayments) {
            if ("en_retard".equals(paiement.getStatut()) && 
                paiement.getDatePaiement() != null && 
                paiement.getDatePaiement().isBefore(today.minusDays(7))) {
                
                notifyPaymentOverdue(paiement);
            }
        }
    }

    public void checkForExpiringContracts() {
        List<Contrat> allContracts = contratService.findAll();
        LocalDate today = LocalDate.now();
        LocalDate in30Days = today.plusDays(30);
        
        for (Contrat contrat : allContracts) {
            if (contrat.getDateFin().isAfter(today) && contrat.getDateFin().isBefore(in30Days)) {
                long daysUntilExpiry = today.until(contrat.getDateFin()).getDays();
                notifyContractExpiringSoon(contrat, (int) daysUntilExpiry);
            }
        }
    }

    public void performSystemHealthCheck() {
        try {
            // Check database connectivity
            long userCount = userRepository.count();
            
            // Check memory usage
            Runtime runtime = Runtime.getRuntime();
            long totalMemory = runtime.totalMemory();
            long freeMemory = runtime.freeMemory();
            double memoryUsage = ((totalMemory - freeMemory) * 100.0) / totalMemory;
            
            if (memoryUsage > 90) {
                createSystemAlert(
                    "Mémoire Critique",
                    String.format("Utilisation mémoire: %.1f%%", memoryUsage),
                    NotificationType.CRITICAL,
                    "SYSTEM_MONITOR"
                );
            } else if (memoryUsage > 80) {
                createSystemAlert(
                    "Mémoire Élevée",
                    String.format("Utilisation mémoire: %.1f%%", memoryUsage),
                    NotificationType.WARNING,
                    "SYSTEM_MONITOR"
                );
            }
            
            // Check disk space (simplified)
            long freeSpace = 1024 * 1024 * 1024; // Placeholder - 1GB
            long totalSpace = 10 * 1024 * 1024 * 1024L; // Placeholder - 10GB
            double diskUsage = ((totalSpace - freeSpace) * 100.0) / totalSpace;
            
            if (diskUsage > 95) {
                createSystemAlert(
                    "Espace Disque Critique",
                    String.format("Utilisation disque: %.1f%%", diskUsage),
                    NotificationType.CRITICAL,
                    "SYSTEM_MONITOR"
                );
            }
            
        } catch (Exception e) {
            createSystemAlert(
                "Erreur de Vérification Système",
                "Impossible de vérifier l'état du système: " + e.getMessage(),
                NotificationType.ERROR,
                "SYSTEM_MONITOR"
            );
        }
    }

    // ======================= NOTIFICATION CLEANUP =======================

    public void cleanupOldNotifications(int daysToKeep) {
        LocalDateTime cutoffDate = LocalDateTime.now().minusDays(daysToKeep);
        
        for (List<Notification> notifications : userNotifications.values()) {
            notifications.removeIf(notification -> notification.getTimestamp().isBefore(cutoffDate));
        }
        
        for (List<SystemAlert> alerts : systemAlerts.values()) {
            alerts.removeIf(alert -> alert.getTimestamp().isBefore(cutoffDate) && alert.isResolved());
        }
        
        auditLogService.logSystemEvent(
            "NOTIFICATION_CLEANUP",
            "Nettoyage des notifications antérieures à " + cutoffDate
        );
    }

    // ======================= STATISTICS =======================

    public Map<String, Object> getNotificationStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        // User notification stats
        long totalUserNotifications = userNotifications.values().stream()
            .mapToLong(List::size)
            .sum();
        
        long unreadUserNotifications = userNotifications.values().stream()
            .flatMap(List::stream)
            .filter(n -> !n.isRead())
            .count();
        
        // System alert stats
        List<SystemAlert> allAlerts = getSystemAlerts();
        long totalAlerts = allAlerts.size();
        long unresolvedAlerts = allAlerts.stream()
            .filter(alert -> !alert.isResolved())
            .count();
        long criticalAlerts = allAlerts.stream()
            .filter(alert -> !alert.isResolved() && alert.getSeverity() == NotificationType.CRITICAL)
            .count();
        
        stats.put("totalUserNotifications", totalUserNotifications);
        stats.put("unreadUserNotifications", unreadUserNotifications);
        stats.put("totalSystemAlerts", totalAlerts);
        stats.put("unresolvedAlerts", unresolvedAlerts);
        stats.put("criticalAlerts", criticalAlerts);
        stats.put("activeUsers", userNotifications.size());
        
        return stats;
    }

    public Map<String, Long> getNotificationsByCategory() {
        Map<String, Long> categoryStats = new HashMap<>();
        
        for (NotificationCategory category : NotificationCategory.values()) {
            long count = userNotifications.values().stream()
                .flatMap(List::stream)
                .filter(n -> n.getCategory() == category)
                .count();
            categoryStats.put(category.name(), count);
        }
        
        return categoryStats;
    }

    public List<Map<String, Object>> getRecentActivityFeed(int limit) {
        List<Map<String, Object>> activities = new ArrayList<>();
        
        // Combine notifications and alerts into activity feed
        List<Notification> recentNotifications = userNotifications.values().stream()
            .flatMap(List::stream)
            .sorted((n1, n2) -> n2.getTimestamp().compareTo(n1.getTimestamp()))
            .limit(limit / 2)
            .collect(Collectors.toList());
        
        List<SystemAlert> recentAlerts = getSystemAlerts().stream()
            .limit(limit / 2)
            .collect(Collectors.toList());
        
        // Convert to activity items
        for (Notification notification : recentNotifications) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("id", notification.getId());
            activity.put("type", "notification");
            activity.put("title", notification.getTitle());
            activity.put("message", notification.getMessage());
            activity.put("timestamp", notification.getTimestamp());
            activity.put("severity", notification.getType().name());
            activities.add(activity);
        }
        
        for (SystemAlert alert : recentAlerts) {
            Map<String, Object> activity = new HashMap<>();
            activity.put("id", alert.getId());
            activity.put("type", "alert");
            activity.put("title", alert.getTitle());
            activity.put("message", alert.getMessage());
            activity.put("timestamp", alert.getTimestamp());
            activity.put("severity", alert.getSeverity().name());
            activities.add(activity);
        }
        
        // Sort by timestamp and limit
        return activities.stream()
            .sorted((a1, a2) -> ((LocalDateTime) a2.get("timestamp")).compareTo((LocalDateTime) a1.get("timestamp")))
            .limit(limit)
            .collect(Collectors.toList());
    }
}