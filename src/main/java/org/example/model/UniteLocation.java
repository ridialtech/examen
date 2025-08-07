package org.example.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
public class UniteLocation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String numero;
    private double surface;
    private int pieces;
    private double loyer;
    private String statut; // disponible / occupe

    @ManyToOne
    @JoinColumn(name = "immeuble_id")
    private Immeuble immeuble;
}
