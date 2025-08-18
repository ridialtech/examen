package org.example.model;

import jakarta.persistence.*;

@Entity
public class LocationRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "unite_id")
    private UniteLocation uniteLocation;

    @ManyToOne
    @JoinColumn(name = "locataire_id")
    private Locataire locataire;

    private String statut; // EN_ATTENTE, APPROUVEE, REJETEE

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UniteLocation getUniteLocation() {
        return uniteLocation;
    }

    public void setUniteLocation(UniteLocation uniteLocation) {
        this.uniteLocation = uniteLocation;
    }

    public Locataire getLocataire() {
        return locataire;
    }

    public void setLocataire(Locataire locataire) {
        this.locataire = locataire;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }
}
