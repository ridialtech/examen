package org.example.service.impl;

import org.example.model.Contrat;
import org.example.model.Locataire;
import org.example.model.UniteLocation;
import org.example.repository.ContratRepository;
import org.example.service.ContratService;
import org.example.service.LocataireService;
import org.example.service.UniteLocationService;
import org.example.diti4_examen_java.model.User;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class ContratServiceImpl implements ContratService {
    private final ContratRepository repository;
    private final LocataireService locataireService;
    private final UniteLocationService uniteLocationService;
    private final JavaMailSender mailSender;

    public ContratServiceImpl(ContratRepository repository,
                             LocataireService locataireService,
                             UniteLocationService uniteLocationService,
                             JavaMailSender mailSender) {
        this.repository = repository;
        this.locataireService = locataireService;
        this.uniteLocationService = uniteLocationService;
        this.mailSender = mailSender;
    }

    @Override
    public List<Contrat> findAll() {
        return repository.findAll();
    }

    @Override
    public Contrat findById(Long id) {
        return repository.findById(id).orElse(null);
    }

    @Override
    public List<Contrat> findByLocataire(Locataire locataire) {
        return repository.findByLocataire(locataire);
    }

    @Override
    public List<Contrat> findByUniteLocation(UniteLocation uniteLocation) {
        return repository.findByUniteLocation(uniteLocation);
    }

    @Override
    public List<Contrat> findByOwner(Long ownerId) {
        return repository.findByOwner(ownerId);
    }

    @Override
    public List<Contrat> findActiveContractsByOwner(Long ownerId) {
        return repository.findActiveContractsByOwner(ownerId, LocalDate.now());
    }

    @Override
    public List<Contrat> findExpiringContracts(int daysAhead) {
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusDays(daysAhead);
        return repository.findExpiringContracts(startDate, endDate);
    }

    @Override
    public Contrat findActiveContractByUnite(Long uniteId) {
        return repository.findActiveContractByUnite(uniteId).orElse(null);
    }

    @Override
    public Contrat save(Contrat contrat) {
        return repository.save(contrat);
    }

    @Override
    public Contrat creerContrat(Long locataireId, Long uniteId, LocalDate dateDebut, LocalDate dateFin, double montant) {
        // Validation des paramètres
        if (locataireId == null || uniteId == null || dateDebut == null || dateFin == null) {
            throw new IllegalArgumentException("Tous les paramètres sont requis");
        }
        
        if (dateFin.isBefore(dateDebut)) {
            throw new IllegalArgumentException("La date de fin doit être postérieure à la date de début");
        }
        
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif");
        }

        // Vérifier que l'unité est disponible
        if (!isUniteDisponible(uniteId)) {
            throw new IllegalStateException("Cette unité n'est pas disponible pour la location");
        }

        // Récupérer les entités
        Locataire locataire = locataireService.findById(locataireId);
        UniteLocation unite = uniteLocationService.findById(uniteId);

        if (locataire == null) {
            throw new IllegalArgumentException("Locataire introuvable");
        }
        if (unite == null) {
            throw new IllegalArgumentException("Unité introuvable");
        }

        // Créer le contrat
        Contrat contrat = new Contrat();
        contrat.setLocataire(locataire);
        contrat.setUniteLocation(unite);
        contrat.setDateDebut(dateDebut);
        contrat.setDateFin(dateFin);
        contrat.setMontant(montant);

        // Sauvegarder le contrat
        contrat = repository.save(contrat);

        // Mettre à jour le statut de l'unité
        unite.setStatut("occupe");
        uniteLocationService.save(unite);

        // Envoyer le contrat par e-mail aux deux parties
        sendContractEmails(contrat);

        return contrat;
    }

    @Override
    public Contrat renouvellerContrat(Long contratId, int dureeEnMois) {
        Contrat ancienContrat = findById(contratId);
        if (ancienContrat == null) {
            throw new IllegalArgumentException("Contrat introuvable");
        }

        if (dureeEnMois <= 0) {
            throw new IllegalArgumentException("La durée doit être positive");
        }

        // Créer le nouveau contrat
        Contrat nouveauContrat = new Contrat();
        nouveauContrat.setLocataire(ancienContrat.getLocataire());
        nouveauContrat.setUniteLocation(ancienContrat.getUniteLocation());
        nouveauContrat.setMontant(ancienContrat.getMontant());
        nouveauContrat.setDateDebut(ancienContrat.getDateFin().plusDays(1));
        nouveauContrat.setDateFin(nouveauContrat.getDateDebut().plusMonths(dureeEnMois));

        return repository.save(nouveauContrat);
    }

    @Override
    public void resilierContrat(Long contratId) {
        Contrat contrat = findById(contratId);
        if (contrat == null) {
            throw new IllegalArgumentException("Contrat introuvable");
        }

        // Libérer l'unité
        UniteLocation unite = contrat.getUniteLocation();
        if (unite != null) {
            unite.setStatut("disponible");
            uniteLocationService.save(unite);
        }

        // Mettre à jour la date de fin du contrat à aujourd'hui
        contrat.setDateFin(LocalDate.now());
        repository.save(contrat);
    }

    @Override
    public void delete(Long id) {
        Contrat contrat = findById(id);
        if (contrat != null && contrat.getUniteLocation() != null) {
            // Libérer l'unité avant suppression
            UniteLocation unite = contrat.getUniteLocation();
            unite.setStatut("disponible");
            uniteLocationService.save(unite);
        }
        repository.deleteById(id);
    }

    @Override
    public boolean isUniteDisponible(Long uniteId) {
        UniteLocation unite = uniteLocationService.findById(uniteId);
        if (unite == null) {
            return false;
        }
        
        // Vérifier le statut et s'il n'y a pas de contrat actif
        return "disponible".equals(unite.getStatut()) && 
               findActiveContractByUnite(uniteId) == null;
    }

    @Override
    public boolean isContratActif(Long contratId) {
        Contrat contrat = findById(contratId);
        if (contrat == null) {
            return false;
        }

        LocalDate now = LocalDate.now();
        return contrat.getDateDebut() != null && contrat.getDateFin() != null &&
               !now.isBefore(contrat.getDateDebut()) && now.isBefore(contrat.getDateFin());
    }

    @Override
    public double calculerRevenuTotal(Long ownerId) {
        List<Contrat> contratsActifs = findActiveContractsByOwner(ownerId);
        return contratsActifs.stream()
                .mapToDouble(Contrat::getMontant)
                .sum();
    }

    private void sendContractEmails(Contrat contrat) {
        Locataire locataire = contrat.getLocataire();
        if (locataire != null && locataire.getEmail() != null) {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(locataire.getEmail());
            message.setSubject("Nouveau contrat de location");
            String uniteInfo = contrat.getUniteLocation() != null ? contrat.getUniteLocation().getNumero() : "unité";
            String immeubleNom = (contrat.getUniteLocation() != null && contrat.getUniteLocation().getImmeuble() != null)
                    ? contrat.getUniteLocation().getImmeuble().getNom() : "immeuble";
            message.setText("Bonjour " + locataire.getNom() + ",\n\n" +
                    "Un nouveau contrat a été créé pour l'unité " + uniteInfo +
                    " de l'immeuble " + immeubleNom + ".\n" +
                    "Période: " + contrat.getDateDebut() + " au " + contrat.getDateFin() + ".\n" +
                    "Montant: " + contrat.getMontant() + "€.\n\n" +
                    "Cordialement,\nAdministration");
            mailSender.send(message);
        }

        UniteLocation unite = contrat.getUniteLocation();
        if (unite != null && unite.getImmeuble() != null) {
            User owner = unite.getImmeuble().getOwner();
            if (owner != null && owner.getEmail() != null) {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(owner.getEmail());
                message.setSubject("Nouveau contrat pour votre propriété");
                message.setText("Bonjour " + owner.getFullName() + ",\n\n" +
                        "Un nouveau contrat a été signé pour l'unité " + unite.getNumero() +
                        " de l'immeuble " + unite.getImmeuble().getNom() + ".\n" +
                        "Locataire: " + (locataire != null ? locataire.getNom() : "") + ".\n" +
                        "Période: " + contrat.getDateDebut() + " au " + contrat.getDateFin() + ".\n" +
                        "Montant: " + contrat.getMontant() + "€.\n\n" +
                        "Cordialement,\nAdministration");
                mailSender.send(message);
            }
        }
    }
}
