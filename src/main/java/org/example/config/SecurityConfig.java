package org.example.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    private final UserDetailsService userDetailsService;

    public SecurityConfig(@Qualifier("customUserDetailsService") UserDetailsService userDetailsService) {
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Pages publiques (respect de la loi de l'accessibilité)
                .requestMatchers("/", "/login", "/register", "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                
                // Admin: accès complet (loi de la hiérarchie)
                .requestMatchers("/admin/**", "/users/**").hasRole("ADMIN")
                
                // Dashboard: accessible à tous les utilisateurs authentifiés
                .requestMatchers("/dashboard").hasAnyRole("ADMIN", "OWNER", "TENANT")
                
                // Propriétaire: gestion immobilière complète (loi de la segmentation)
                .requestMatchers("/immeubles/**", "/unites/**", "/contrats/**", "/paiements/**").hasAnyRole("ADMIN", "OWNER")
                
                // Locataire: accès restreint à ses données (loi de la confidentialité)
                .requestMatchers("/tenant/**", "/locations/mes-contrats", "/my-payments").hasAnyRole("ADMIN", "OWNER", "TENANT")
                
                // Autres pages nécessitent une authentification
                .anyRequest().authenticated())
            .userDetailsService(userDetailsService)
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/dashboard", true) // Loi de la direction claire
                .failureUrl("/login?error=true")
                .permitAll())
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .permitAll());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}