package org.example.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String email;
    private String motDePasse;
    @Enumerated(EnumType.STRING)
    private Role role;

    public enum Role {
        LOCATAIRE,
        PROPRIETAIRE,
        ADMIN
    }
}
