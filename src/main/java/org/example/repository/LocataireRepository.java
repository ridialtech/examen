package org.example.repository;

import org.example.model.Locataire;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LocataireRepository extends JpaRepository<Locataire, Long> {
    Optional<Locataire> findByEmail(String email);
}
