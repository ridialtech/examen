package org.example.service;

import org.example.model.LocationRequest;

import java.time.LocalDate;
import java.util.List;

public interface LocationRequestService {
    LocationRequest createRequest(Long locataireId, Long uniteId);
    List<LocationRequest> findPending();
    List<LocationRequest> findPendingByOwner(Long ownerId);

    LocationRequest approveRequest(Long requestId, LocalDate dateDebut, LocalDate dateFin, double montant);
}
