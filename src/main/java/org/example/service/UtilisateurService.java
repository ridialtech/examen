package org.example.service;

import org.example.model.Utilisateur;

public interface UtilisateurService {
    Utilisateur register(Utilisateur utilisateur);
    Utilisateur findByEmail(String email);
}
