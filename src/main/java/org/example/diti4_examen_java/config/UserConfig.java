package org.example.diti4_examen_java.config;

import org.example.diti4_examen_java.model.Role;
import org.example.diti4_examen_java.model.User;
import org.example.diti4_examen_java.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class UserConfig {


    @Bean
    CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            createUser(userRepository, encoder, "administrateur@local.com", Role.ADMIN);
            createUser(userRepository, encoder, "proprietaire@local.com", Role.OWNER);
            createUser(userRepository, encoder, "locataire@local.com", Role.TENANT);
        };
    }

    private void createUser(UserRepository repo, PasswordEncoder encoder, String email, Role role) {
        repo.findByEmail(email).orElseGet(() -> {
            User user = new User();
            user.setEmail(email);
            user.setPassword(encoder.encode("password"));
            user.setRole(role);
            
            // Set required fields based on role
            switch (role) {
                case ADMIN -> {
                    user.setFirstName("Administrateur");
                    user.setLastName("ImmoGest");
                }
                case OWNER -> {
                    user.setFirstName("Propriétaire");
                    user.setLastName("ImmoGest");
                }
                case TENANT -> {
                    user.setFirstName("Locataire");
                    user.setLastName("ImmoGest");
                }
            }
            user.setEnabled(true);
            
            return repo.save(user);
        });
    }
}
