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
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    CommandLineRunner initUsers(UserRepository userRepository, PasswordEncoder encoder) {
        return args -> {
            createUser(userRepository, encoder, "admin@demo.com", Role.ADMIN);
            createUser(userRepository, encoder, "owner@demo.com", Role.OWNER);
            createUser(userRepository, encoder, "tenant@demo.com", Role.TENANT);
        };
    }

    private void createUser(UserRepository repo, PasswordEncoder encoder, String email, Role role) {
        repo.findByEmail(email).orElseGet(() -> {
            User user = new User();
            user.setEmail(email);
            user.setPassword(encoder.encode("password"));
            user.setRole(role);
            return repo.save(user);
        });
    }
}
