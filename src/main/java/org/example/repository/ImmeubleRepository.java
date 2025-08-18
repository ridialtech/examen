package org.example.repository;

import org.example.model.Immeuble;
import org.example.diti4_examen_java.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ImmeubleRepository extends JpaRepository<Immeuble, Long> {
    
    List<Immeuble> findByOwner(User owner);
    
    @Query("SELECT i FROM Immeuble i WHERE i.owner = :owner AND i.statutGestion = :statut")
    List<Immeuble> findByOwnerAndStatutGestion(@Param("owner") User owner, @Param("statut") String statut);
    
    @Query("SELECT i FROM Immeuble i WHERE i.owner = :owner ORDER BY i.nom ASC")
    List<Immeuble> findByOwnerOrderByNom(@Param("owner") User owner);
    
    @Query("SELECT COUNT(i) FROM Immeuble i WHERE i.owner = :owner")
    long countByOwner(@Param("owner") User owner);
    
    @Query("SELECT i FROM Immeuble i WHERE i.typeImmeuble = :type")
    List<Immeuble> findByTypeImmeuble(@Param("type") String type);
}
