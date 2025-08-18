package org.example.repository;

import org.example.model.LocationRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationRequestRepository extends JpaRepository<LocationRequest, Long> {
    List<LocationRequest> findByStatut(String statut);

    List<LocationRequest> findByUniteLocation_Immeuble_Owner_IdAndStatut(Long ownerId, String statut);

}
