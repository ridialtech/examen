package org.example.repository;

import org.example.model.UniteLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UniteLocationRepository extends JpaRepository<UniteLocation, Long> {

    @Query("SELECT u FROM UniteLocation u WHERE " +
           "(:minLoyer IS NULL OR u.loyer >= :minLoyer) AND " +
           "(:maxLoyer IS NULL OR u.loyer <= :maxLoyer) AND " +
           "(:pieces IS NULL OR u.pieces = :pieces) AND " +
           "(:adresse IS NULL OR LOWER(u.immeuble.adresse) LIKE LOWER(CONCAT('%', :adresse, '%'))) AND " +
           "(:statut IS NULL OR u.statut = :statut)")
    List<UniteLocation> search(@Param("minLoyer") Double minLoyer,
                               @Param("maxLoyer") Double maxLoyer,
                               @Param("pieces") Integer pieces,
                               @Param("adresse") String adresse,
                               @Param("statut") String statut);

}
