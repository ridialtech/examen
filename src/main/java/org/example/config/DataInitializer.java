package org.example.config;

import org.example.model.*;
import org.example.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;
import java.util.Arrays;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initData(ImmeubleRepository immeubleRepository,
                              UniteLocationRepository uniteLocationRepository,
                              LocataireRepository locataireRepository,
                              ContratRepository contratRepository,
                              PaiementRepository paiementRepository) {
        return args -> {
            // Vérifier si les données existent déjà
            if (immeubleRepository.count() > 0) {
                return; // Les données existent déjà
            }

            // Créer des immeubles
            Immeuble immeuble1 = new Immeuble();
            immeuble1.setNom("Résidence Les Palmiers");
            immeuble1.setAdresse("Avenue Hassan II, Dakar");
            immeuble1.setDescription("Immeuble moderne avec vue sur mer");
            immeuble1.setEquipements(Arrays.asList("Ascenseur", "Gardien", "Parking"));
            immeuble1 = immeubleRepository.save(immeuble1);

            Immeuble immeuble2 = new Immeuble();
            immeuble2.setNom("Résidence Almadies");
            immeuble2.setAdresse("Zone Almadies, Dakar");
            immeuble2.setDescription("Résidence de standing avec piscine");
            immeuble2.setEquipements(Arrays.asList("Piscine", "Salle de sport", "Sécurité 24h"));
            immeuble2 = immeubleRepository.save(immeuble2);

            // Créer des unités de location
            UniteLocation unite1 = new UniteLocation();
            unite1.setNumero("101");
            unite1.setSurface(45.0);
            unite1.setPieces(2);
            unite1.setLoyer(400000.0);
            unite1.setStatut("disponible");
            unite1.setImmeuble(immeuble1);
            uniteLocationRepository.save(unite1);

            UniteLocation unite2 = new UniteLocation();
            unite2.setNumero("102");
            unite2.setSurface(65.0);
            unite2.setPieces(3);
            unite2.setLoyer(550000.0);
            unite2.setStatut("disponible");
            unite2.setImmeuble(immeuble1);
            uniteLocationRepository.save(unite2);

            UniteLocation unite3 = new UniteLocation();
            unite3.setNumero("201");
            unite3.setSurface(80.0);
            unite3.setPieces(4);
            unite3.setLoyer(750000.0);
            unite3.setStatut("occupe");
            unite3.setImmeuble(immeuble2);
            UniteLocation unite3Saved = uniteLocationRepository.save(unite3);

            UniteLocation unite4 = new UniteLocation();
            unite4.setNumero("202");
            unite4.setSurface(55.0);
            unite4.setPieces(3);
            unite4.setLoyer(600000.0);
            unite4.setStatut("disponible");
            unite4.setImmeuble(immeuble2);
            uniteLocationRepository.save(unite4);

            // Créer des locataires - avec le bon email pour la démonstration
            Locataire locataire1 = new Locataire();
            locataire1.setNom("Locataire ImmoGest");
            locataire1.setEmail("locataire@local.com"); // Email correspondant au compte utilisateur
            Locataire locataire1Saved = locataireRepository.save(locataire1);

            Locataire locataire2 = new Locataire();
            locataire2.setNom("Fatou Ba");
            locataire2.setEmail("fatou.ba@email.sn");
            locataireRepository.save(locataire2);

            Locataire locataire3 = new Locataire();
            locataire3.setNom("Moussa Sow");
            locataire3.setEmail("moussa.sow@email.sn");
            locataireRepository.save(locataire3);

            // Créer un contrat exemple
            Contrat contrat1 = new Contrat();
            contrat1.setLocataire(locataire1Saved);
            contrat1.setUniteLocation(unite3Saved);
            contrat1.setDateDebut(LocalDate.of(2024, 1, 1));
            contrat1.setDateFin(LocalDate.of(2024, 12, 31));
            contrat1.setMontant(750000.0);
            Contrat contrat1Saved = contratRepository.save(contrat1);

            // Créer quelques paiements exemple
            Paiement paiement1 = new Paiement();
            paiement1.setContrat(contrat1Saved);
            paiement1.setMontant(750000.0);
            paiement1.setDatePaiement(LocalDate.of(2024, 1, 5));
            paiement1.setStatut("payé");
            paiementRepository.save(paiement1);

            Paiement paiement2 = new Paiement();
            paiement2.setContrat(contrat1Saved);
            paiement2.setMontant(750000.0);
            paiement2.setDatePaiement(LocalDate.of(2024, 2, 5));
            paiement2.setStatut("payé");
            paiementRepository.save(paiement2);

            Paiement paiement3 = new Paiement();
            paiement3.setContrat(contrat1Saved);
            paiement3.setMontant(750000.0);
            paiement3.setDatePaiement(LocalDate.of(2024, 3, 5));
            paiement3.setStatut("en_attente");
            paiementRepository.save(paiement3);

            System.out.println("✅ Données d'exemple créées avec succès !");
        };
    }
}