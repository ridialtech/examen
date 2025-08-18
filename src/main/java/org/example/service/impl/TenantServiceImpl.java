package org.example.service.impl;

import org.example.model.*;
import org.example.diti4_examen_java.model.User;
import org.example.repository.*;
import org.example.service.TenantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class TenantServiceImpl implements TenantService {
    
    @Autowired
    private LocataireRepository locataireRepository;
    
    @Autowired
    private ContratRepository contratRepository;
    
    @Autowired
    private PaiementRepository paiementRepository;
    
    @Autowired
    private MaintenanceRequestRepository maintenanceRequestRepository;
    
    @Autowired
    private TenantMessageRepository tenantMessageRepository;
    
    @Autowired
    private TenantDocumentRepository tenantDocumentRepository;
    
    @Override
    public Optional<Locataire> findTenantByEmail(String email) {
        return locataireRepository.findByEmail(email);
    }
    
    @Override
    public Locataire getCurrentTenant(String userEmail) {
        return findTenantByEmail(userEmail)
            .orElseThrow(() -> new RuntimeException("Locataire non trouvé pour l'email: " + userEmail));
    }
    
    @Override
    public List<Contrat> getTenantContracts(Locataire tenant) {
        return contratRepository.findByLocataire(tenant);
    }
    
    @Override
    public Optional<Contrat> getCurrentContract(Locataire tenant) {
        List<Contrat> contracts = getTenantContracts(tenant);
        return contracts.stream()
            .filter(contract -> contract.getDateFin().isAfter(LocalDate.now()))
            .findFirst();
    }
    
    @Override
    public Contrat getContractDetails(Long contractId, Locataire tenant) {
        Contrat contract = contratRepository.findById(contractId)
            .orElseThrow(() -> new RuntimeException("Contrat non trouvé"));
        
        if (!isTenantAuthorizedForContract(tenant, contractId)) {
            throw new SecurityException("Accès non autorisé à ce contrat");
        }
        
        return contract;
    }
    
    @Override
    public boolean isTenantAuthorizedForContract(Locataire tenant, Long contractId) {
        Optional<Contrat> contract = contratRepository.findById(contractId);
        return contract.isPresent() && contract.get().getLocataire().getId().equals(tenant.getId());
    }
    
    @Override
    public List<Paiement> getTenantPaymentHistory(Locataire tenant) {
        List<Contrat> contracts = getTenantContracts(tenant);
        return paiementRepository.findByContratIn(contracts).stream()
            .sorted((p1, p2) -> p2.getDatePaiement().compareTo(p1.getDatePaiement()))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Paiement> getTenantPaymentsByContract(Locataire tenant, Long contractId) {
        Contrat contract = getContractDetails(contractId, tenant);
        List<Contrat> contracts = List.of(contract);
        return paiementRepository.findByContratIn(contracts).stream()
            .sorted((p1, p2) -> p2.getDatePaiement().compareTo(p1.getDatePaiement()))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Paiement> getOverduePayments(Locataire tenant) {
        return getTenantPaymentHistory(tenant).stream()
            .filter(payment -> "en_retard".equals(payment.getStatut()) || 
                             (payment.getDatePaiement().isBefore(LocalDate.now()) && !"paye".equals(payment.getStatut())))
            .collect(Collectors.toList());
    }
    
    @Override
    public List<Paiement> getUpcomingPayments(Locataire tenant, int daysAhead) {
        LocalDate futureDate = LocalDate.now().plusDays(daysAhead);
        return getTenantPaymentHistory(tenant).stream()
            .filter(payment -> payment.getDatePaiement().isAfter(LocalDate.now()) && 
                             payment.getDatePaiement().isBefore(futureDate) &&
                             !"paye".equals(payment.getStatut()))
            .collect(Collectors.toList());
    }
    
    @Override
    public double getTotalPaidAmount(Locataire tenant) {
        return getTenantPaymentHistory(tenant).stream()
            .filter(payment -> "paye".equals(payment.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();
    }
    
    @Override
    public double getTotalOutstandingAmount(Locataire tenant) {
        return getTenantPaymentHistory(tenant).stream()
            .filter(payment -> !"paye".equals(payment.getStatut()))
            .mapToDouble(Paiement::getMontant)
            .sum();
    }
    
    @Override
    public List<MaintenanceRequest> getTenantMaintenanceRequests(Locataire tenant) {
        // Note: We need to find maintenance requests by the tenant's units
        List<Contrat> contracts = getTenantContracts(tenant);
        List<Immeuble> immeubles = contracts.stream()
            .map(contract -> contract.getUniteLocation().getImmeuble())
            .distinct()
            .collect(Collectors.toList());
        return maintenanceRequestRepository.findByImmeubleIn(immeubles).stream()
            .filter(request -> contracts.stream()
                .anyMatch(contract -> contract.getUniteLocation().getId().equals(
                    request.getUniteLocation() != null ? request.getUniteLocation().getId() : null)))
            .collect(Collectors.toList());
    }
    
    @Override
    public MaintenanceRequest createMaintenanceRequest(MaintenanceRequest request, Locataire tenant, User requestedBy) {
        // Vérifier que le locataire a bien accès à l'unité de location
        Optional<Contrat> currentContract = getCurrentContract(tenant);
        if (currentContract.isPresent()) {
            request.setUniteLocation(currentContract.get().getUniteLocation());
            request.setImmeuble(currentContract.get().getUniteLocation().getImmeuble());
            request.setRequestedBy(requestedBy);
            request.setDateCreation(LocalDateTime.now());
            return maintenanceRequestRepository.save(request);
        }
        throw new RuntimeException("Aucun contrat actif trouvé pour ce locataire");
    }
    
    @Override
    public Optional<MaintenanceRequest> getMaintenanceRequestById(Long requestId, Locataire tenant) {
        Optional<MaintenanceRequest> request = maintenanceRequestRepository.findById(requestId);
        if (request.isPresent()) {
            // Vérifier que la demande appartient bien au locataire
            List<MaintenanceRequest> tenantRequests = getTenantMaintenanceRequests(tenant);
            if (tenantRequests.stream().anyMatch(mr -> mr.getId().equals(requestId))) {
                return request;
            }
        }
        return Optional.empty();
    }
    
    @Override
    public List<MaintenanceRequest> getMaintenanceRequestsByStatus(Locataire tenant, MaintenanceRequest.MaintenanceStatus status) {
        return getTenantMaintenanceRequests(tenant).stream()
            .filter(request -> request.getStatut() == status)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<MaintenanceRequest> getUrgentMaintenanceRequests(Locataire tenant) {
        return getTenantMaintenanceRequests(tenant).stream()
            .filter(MaintenanceRequest::isUrgent)
            .collect(Collectors.toList());
    }
    
    @Override
    public List<TenantMessage> getTenantMessages(Locataire tenant) {
        return tenantMessageRepository.findByLocataireOrderByCreatedAtDesc(tenant);
    }
    
    @Override
    public List<TenantMessage> getUnreadMessages(Locataire tenant, User user) {
        return tenantMessageRepository.findByRecipientAndStatusOrderByCreatedAtDesc(
            user, TenantMessage.MessageStatus.UNREAD);
    }
    
    @Override
    public TenantMessage sendMessage(TenantMessage message) {
        message.setCreatedAt(LocalDateTime.now());
        return tenantMessageRepository.save(message);
    }
    
    @Override
    public void markMessageAsRead(Long messageId, User user) {
        Optional<TenantMessage> messageOpt = tenantMessageRepository.findById(messageId);
        if (messageOpt.isPresent()) {
            TenantMessage message = messageOpt.get();
            if (message.getRecipient().getId().equals(user.getId())) {
                message.markAsRead();
                tenantMessageRepository.save(message);
            }
        }
    }
    
    @Override
    public long getUnreadMessageCount(Locataire tenant, User user) {
        return tenantMessageRepository.countByRecipientAndStatus(user, TenantMessage.MessageStatus.UNREAD);
    }
    
    @Override
    public List<TenantMessage> getMessagesByCategory(Locataire tenant, TenantMessage.MessageCategory category) {
        return tenantMessageRepository.findByLocataireAndCategoryOrderByCreatedAtDesc(tenant, category);
    }
    
    @Override
    public List<TenantDocument> getTenantDocuments(Locataire tenant) {
        return tenantDocumentRepository.findByLocataireAndIsActiveTrueOrderByUploadedAtDesc(tenant);
    }
    
    @Override
    public List<TenantDocument> getDocumentsByType(Locataire tenant, TenantDocument.DocumentType type) {
        return tenantDocumentRepository.findByLocataireAndTypeAndIsActiveTrueOrderByUploadedAtDesc(tenant, type);
    }
    
    @Override
    public List<TenantDocument> getContractDocuments(Locataire tenant, Long contractId) {
        Contrat contract = getContractDetails(contractId, tenant);
        return tenantDocumentRepository.findByContratAndIsActiveTrueOrderByUploadedAtDesc(contract);
    }
    
    @Override
    public List<TenantDocument> getPaymentReceipts(Locataire tenant) {
        return tenantDocumentRepository.findPaymentReceipts(tenant);
    }
    
    @Override
    public List<TenantDocument> getLeaseDocuments(Locataire tenant) {
        return tenantDocumentRepository.findLeaseDocuments(tenant);
    }
    
    @Override
    public List<TenantDocument> getExpiringDocuments(Locataire tenant, int daysAhead) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime futureDate = now.plusDays(daysAhead);
        return tenantDocumentRepository.findExpiringDocuments(tenant, now, futureDate);
    }
    
    @Override
    public List<TenantDocument> getExpiredDocuments(Locataire tenant) {
        return tenantDocumentRepository.findExpiredDocuments(tenant, LocalDateTime.now());
    }
    
    @Override
    public Optional<TenantDocument> getDocumentById(Long documentId, Locataire tenant) {
        Optional<TenantDocument> document = tenantDocumentRepository.findById(documentId);
        if (document.isPresent() && document.get().getLocataire().getId().equals(tenant.getId())) {
            return document;
        }
        return Optional.empty();
    }
    
    @Override
    public TenantDashboardStats getDashboardStats(Locataire tenant) {
        List<Contrat> contracts = getTenantContracts(tenant);
        int activeContracts = (int) contracts.stream()
            .filter(contract -> contract.getDateFin().isAfter(LocalDate.now()))
            .count();
        
        double totalOutstanding = getTotalOutstandingAmount(tenant);
        
        int pendingMaintenanceRequests = getMaintenanceRequestsByStatus(tenant, 
            MaintenanceRequest.MaintenanceStatus.PENDING).size();
        
        // Pour les messages non lus, nous devons faire avec les données disponibles
        int unreadMessages = getTenantMessages(tenant).size(); // Approximation
        
        int expiringDocuments = getExpiringDocuments(tenant, 30).size();
        
        boolean hasOverduePayments = !getOverduePayments(tenant).isEmpty();
        
        String currentPropertyAddress = getCurrentContract(tenant)
            .map(contract -> contract.getUniteLocation().getImmeuble().getAdresse())
            .orElse("Aucune propriété active");
        
        List<Paiement> upcomingPayments = getUpcomingPayments(tenant, 30);
        LocalDate nextPaymentDue = upcomingPayments.stream()
            .map(Paiement::getDatePaiement)
            .min(LocalDate::compareTo)
            .orElse(null);
        
        double nextPaymentAmount = upcomingPayments.stream()
            .filter(payment -> nextPaymentDue != null && payment.getDatePaiement().equals(nextPaymentDue))
            .mapToDouble(Paiement::getMontant)
            .sum();
        
        return new TenantDashboardStats(
            activeContracts,
            totalOutstanding,
            pendingMaintenanceRequests,
            unreadMessages,
            expiringDocuments,
            hasOverduePayments,
            currentPropertyAddress,
            nextPaymentDue,
            nextPaymentAmount
        );
    }
    
    @Override
    public List<TenantNotification> getTenantNotifications(Locataire tenant) {
        List<TenantNotification> notifications = new ArrayList<>();
        
        // Paiements en retard
        if (hasOverduePayments(tenant)) {
            notifications.add(new TenantNotification(
                TenantNotification.NotificationType.PAYMENT_OVERDUE,
                "Paiements en retard",
                "Vous avez des paiements en retard. Veuillez régulariser votre situation.",
                "/tenant/payments",
                true
            ));
        }
        
        // Paiements à venir
        List<Paiement> upcomingPayments = getUpcomingPayments(tenant, 7);
        if (!upcomingPayments.isEmpty()) {
            notifications.add(new TenantNotification(
                TenantNotification.NotificationType.PAYMENT_DUE,
                "Paiement à venir",
                "Vous avez un paiement prévu dans les 7 prochains jours.",
                "/tenant/payments",
                false
            ));
        }
        
        // Documents expirant
        if (hasExpiringDocuments(tenant)) {
            notifications.add(new TenantNotification(
                TenantNotification.NotificationType.DOCUMENT_EXPIRING,
                "Documents expirant",
                "Certains de vos documents arrivent à expiration.",
                "/tenant/documents",
                false
            ));
        }
        
        // Demandes de maintenance urgentes
        if (hasUrgentMaintenanceRequests(tenant)) {
            notifications.add(new TenantNotification(
                TenantNotification.NotificationType.MAINTENANCE_UPDATE,
                "Demandes urgentes",
                "Vous avez des demandes de maintenance urgentes.",
                "/tenant/maintenance",
                true
            ));
        }
        
        return notifications;
    }
    
    @Override
    public boolean hasOverduePayments(Locataire tenant) {
        return !getOverduePayments(tenant).isEmpty();
    }
    
    @Override
    public boolean hasUrgentMaintenanceRequests(Locataire tenant) {
        return !getUrgentMaintenanceRequests(tenant).isEmpty();
    }
    
    @Override
    public boolean hasExpiringDocuments(Locataire tenant) {
        return !getExpiringDocuments(tenant, 30).isEmpty();
    }
}