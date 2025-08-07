package org.example.service.impl;

import org.example.model.Paiement;
import org.example.model.Locataire;
import org.example.repository.PaiementRepository;
import org.example.service.ReminderService;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReminderServiceImpl implements ReminderService {
    private final PaiementRepository paiementRepository;
    private final JavaMailSender mailSender;

    public ReminderServiceImpl(PaiementRepository paiementRepository, JavaMailSender mailSender) {
        this.paiementRepository = paiementRepository;
        this.mailSender = mailSender;
    }

    @Override
    @Scheduled(cron = "0 0 9 * * *")
    public void sendPaymentReminders() {
        List<Paiement> latePayments = paiementRepository.findByStatut("en_retard");
        for (Paiement paiement : latePayments) {
            Locataire locataire = paiement.getContrat().getLocataire();
            if (locataire != null && locataire.getEmail() != null) {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(locataire.getEmail());
                message.setSubject("Rappel de paiement");
                message.setText("Bonjour " + locataire.getNom() + ", votre paiement de " + paiement.getMontant() + " est en retard.");
                mailSender.send(message);
            }
        }
    }
}
