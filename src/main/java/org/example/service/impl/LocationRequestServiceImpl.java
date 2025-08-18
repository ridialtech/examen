package org.example.service.impl;

import org.example.model.LocationRequest;
import org.example.service.LocationRequestService;
import org.example.repository.LocationRequestRepository;
import org.example.service.ContratService;
import org.example.service.LocataireService;
import org.example.service.UniteLocationService;
import org.example.model.Locataire;
import org.example.model.UniteLocation;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class LocationRequestServiceImpl implements LocationRequestService {
    private final LocationRequestRepository repository;
    private final LocataireService locataireService;
    private final UniteLocationService uniteLocationService;
    private final ContratService contratService;

    public LocationRequestServiceImpl(LocationRequestRepository repository,
                                      LocataireService locataireService,
                                      UniteLocationService uniteLocationService,
                                      ContratService contratService) {
        this.repository = repository;
        this.locataireService = locataireService;
        this.uniteLocationService = uniteLocationService;
        this.contratService = contratService;
    }

    @Override
    public LocationRequest createRequest(Long locataireId, Long uniteId) {
        Locataire locataire = locataireService.findById(locataireId);
        UniteLocation unite = uniteLocationService.findById(uniteId);
        if (locataire == null || unite == null) {
            throw new IllegalArgumentException("Locataire ou unité introuvable");
        }
        LocationRequest request = new LocationRequest();
        request.setLocataire(locataire);
        request.setUniteLocation(unite);
        request.setStatut("EN_ATTENTE");
        return repository.saveAndFlush(request);

    }

    @Override
    public List<LocationRequest> findPending() {
        return repository.findByStatut("EN_ATTENTE");
    }

    @Override
    public List<LocationRequest> findPendingByOwner(Long ownerId) {
        return repository.findByUniteLocation_Immeuble_Owner_IdAndStatut(ownerId, "EN_ATTENTE");
    }

    @Override

    public LocationRequest approveRequest(Long requestId, LocalDate dateDebut, LocalDate dateFin, double montant) {
        LocationRequest request = repository.findById(requestId)
            .orElseThrow(() -> new IllegalArgumentException("Demande introuvable"));
        contratService.creerContrat(request.getLocataire().getId(),
                                    request.getUniteLocation().getId(),
                                    dateDebut, dateFin, montant);
        request.setStatut("APPROUVEE");
        return repository.save(request);
    }
}
