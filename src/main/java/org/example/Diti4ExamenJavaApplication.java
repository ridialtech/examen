package org.example;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import org.example.model.Utilisateur;
import org.example.service.UtilisateurService;

@SpringBootApplication
@EnableScheduling

public class Diti4ExamenJavaApplication {
    public static void main(String[] args) {
        SpringApplication.run(Diti4ExamenJavaApplication.class, args);
    }

    @Bean
    CommandLineRunner init(UtilisateurService utilisateurService) {
        return args -> {
            if (utilisateurService.findByEmail("admin@local") == null) {
                Utilisateur admin = new Utilisateur();
                admin.setNom("Admin");
                admin.setEmail("admin@local");
                admin.setMotDePasse("admin");
                admin.setRole(Utilisateur.Role.ADMIN);
                utilisateurService.register(admin);
            }
        };
    }

}
