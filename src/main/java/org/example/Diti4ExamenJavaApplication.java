package org.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import org.example.model.Locataire;
import org.example.model.Utilisateur;
import org.example.service.LocataireService;
import org.example.service.UtilisateurService;

@SpringBootApplication
@EnableScheduling
public class Diti4ExamenJavaApplication {
    public static void main(String[] args) {
        SpringApplication.run(Diti4ExamenJavaApplication.class, args);
    }

    @Bean
    CommandLineRunner init(UtilisateurService utilisateurService, LocataireService locataireService) {
        return args -> {
            if (utilisateurService.findByEmail("admin@local") == null) {
                Utilisateur admin = new Utilisateur();
                admin.setNom("Admin");
                admin.setEmail("admin@local");
                admin.setMotDePasse("admin");
                admin.setRole(Utilisateur.Role.ADMIN);
                utilisateurService.register(admin);
            }

            if (utilisateurService.findByEmail("proprietaire@local") == null) {
                Utilisateur owner = new Utilisateur();
                owner.setNom("Propriétaire");
                owner.setEmail("proprietaire@local");
                owner.setMotDePasse("proprietaire");
                owner.setRole(Utilisateur.Role.PROPRIETAIRE);
                utilisateurService.register(owner);
            }

            if (utilisateurService.findByEmail("locataire@local") == null) {
                Utilisateur locUser = new Utilisateur();
                locUser.setNom("Locataire");
                locUser.setEmail("locataire@local");
                locUser.setMotDePasse("locataire");
                locUser.setRole(Utilisateur.Role.LOCATAIRE);
                utilisateurService.register(locUser);

                if (locataireService.findByEmail("locataire@local") == null) {
                    Locataire locataire = new Locataire();
                    locataire.setNom("Locataire");
                    locataire.setEmail("locataire@local");
                    locataireService.save(locataire);
                }
            }
        };
    }
}
