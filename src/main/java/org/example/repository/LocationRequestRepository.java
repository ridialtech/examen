package org.example.repository;

import org.example.model.LocationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationRequestRepository extends JpaRepository<LocationRequest, Long> {
    List<LocationRequest> findByStatut(String statut);
}
