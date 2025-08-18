package org.example.service;

import org.example.model.*;
import org.example.diti4_examen_java.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TenantService {
    
    // Locataire management
    Optional<Locataire> findTenantByEmail(String email);
    Locataire getCurrentTenant(String userEmail);
    
    // Contract management
    List<Contrat> getTenantContracts(Locataire tenant);
    Optional<Contrat> getCurrentContract(Locataire tenant);
    Contrat getContractDetails(Long contractId, Locataire tenant);
    boolean isTenantAuthorizedForContract(Locataire tenant, Long contractId);
    
    // Payment management
    List<Paiement> getTenantPaymentHistory(Locataire tenant);
    List<Paiement> getTenantPaymentsByContract(Locataire tenant, Long contractId);
    List<Paiement> getOverduePayments(Locataire tenant);
    List<Paiement> getUpcomingPayments(Locataire tenant, int daysAhead);
    double getTotalPaidAmount(Locataire tenant);
    double getTotalOutstandingAmount(Locataire tenant);
    
    // Maintenance requests
    List<MaintenanceRequest> getTenantMaintenanceRequests(Locataire tenant);
    MaintenanceRequest createMaintenanceRequest(MaintenanceRequest request, Locataire tenant, User requestedBy);
    Optional<MaintenanceRequest> getMaintenanceRequestById(Long requestId, Locataire tenant);
    List<MaintenanceRequest> getMaintenanceRequestsByStatus(Locataire tenant, MaintenanceRequest.MaintenanceStatus status);
    List<MaintenanceRequest> getUrgentMaintenanceRequests(Locataire tenant);
    
    // Messages and communication
    List<TenantMessage> getTenantMessages(Locataire tenant);
    List<TenantMessage> getUnreadMessages(Locataire tenant, User user);
    TenantMessage sendMessage(TenantMessage message);
    void markMessageAsRead(Long messageId, User user);
    long getUnreadMessageCount(Locataire tenant, User user);
    List<TenantMessage> getMessagesByCategory(Locataire tenant, TenantMessage.MessageCategory category);
    
    // Document management
    List<TenantDocument> getTenantDocuments(Locataire tenant);
    List<TenantDocument> getDocumentsByType(Locataire tenant, TenantDocument.DocumentType type);
    List<TenantDocument> getContractDocuments(Locataire tenant, Long contractId);
    List<TenantDocument> getPaymentReceipts(Locataire tenant);
    List<TenantDocument> getLeaseDocuments(Locataire tenant);
    List<TenantDocument> getExpiringDocuments(Locataire tenant, int daysAhead);
    List<TenantDocument> getExpiredDocuments(Locataire tenant);
    Optional<TenantDocument> getDocumentById(Long documentId, Locataire tenant);
    
    // Dashboard statistics
    TenantDashboardStats getDashboardStats(Locataire tenant);
    
    // Notification and alerts
    List<TenantNotification> getTenantNotifications(Locataire tenant);
    boolean hasOverduePayments(Locataire tenant);
    boolean hasUrgentMaintenanceRequests(Locataire tenant);
    boolean hasExpiringDocuments(Locataire tenant);
    
    // Inner class for dashboard statistics
    class TenantDashboardStats {
        private final int activeContracts;
        private final double totalOutstanding;
        private final int pendingMaintenanceRequests;
        private final int unreadMessages;
        private final int expiringDocuments;
        private final boolean hasOverduePayments;
        private final String currentPropertyAddress;
        private final LocalDate nextPaymentDue;
        private final double nextPaymentAmount;
        
        public TenantDashboardStats(int activeContracts, double totalOutstanding, 
                                  int pendingMaintenanceRequests, int unreadMessages, 
                                  int expiringDocuments, boolean hasOverduePayments,
                                  String currentPropertyAddress, LocalDate nextPaymentDue,
                                  double nextPaymentAmount) {
            this.activeContracts = activeContracts;
            this.totalOutstanding = totalOutstanding;
            this.pendingMaintenanceRequests = pendingMaintenanceRequests;
            this.unreadMessages = unreadMessages;
            this.expiringDocuments = expiringDocuments;
            this.hasOverduePayments = hasOverduePayments;
            this.currentPropertyAddress = currentPropertyAddress;
            this.nextPaymentDue = nextPaymentDue;
            this.nextPaymentAmount = nextPaymentAmount;
        }
        
        // Getters
        public int getActiveContracts() { return activeContracts; }
        public double getTotalOutstanding() { return totalOutstanding; }
        public int getPendingMaintenanceRequests() { return pendingMaintenanceRequests; }
        public int getUnreadMessages() { return unreadMessages; }
        public int getExpiringDocuments() { return expiringDocuments; }
        public boolean isHasOverduePayments() { return hasOverduePayments; }
        public String getCurrentPropertyAddress() { return currentPropertyAddress; }
        public LocalDate getNextPaymentDue() { return nextPaymentDue; }
        public double getNextPaymentAmount() { return nextPaymentAmount; }
    }
    
    // Inner class for tenant notifications
    class TenantNotification {
        public enum NotificationType {
            PAYMENT_DUE, PAYMENT_OVERDUE, MAINTENANCE_UPDATE, 
            MESSAGE_RECEIVED, DOCUMENT_EXPIRING, CONTRACT_EXPIRING
        }
        
        private final NotificationType type;
        private final String title;
        private final String message;
        private final String actionUrl;
        private final boolean isUrgent;
        
        public TenantNotification(NotificationType type, String title, String message, 
                                String actionUrl, boolean isUrgent) {
            this.type = type;
            this.title = title;
            this.message = message;
            this.actionUrl = actionUrl;
            this.isUrgent = isUrgent;
        }
        
        // Getters
        public NotificationType getType() { return type; }
        public String getTitle() { return title; }
        public String getMessage() { return message; }
        public String getActionUrl() { return actionUrl; }
        public boolean isUrgent() { return isUrgent; }
    }
}