package org.example.diti4_examen_java.repository;

import java.util.Optional;

import org.example.diti4_examen_java.model.Role;
import org.example.diti4_examen_java.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    
    // Search methods for admin
    Page<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
        String firstName, String lastName, String email, Pageable pageable);
    
    Page<User> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseAndRole(
        String firstName, String lastName, String email, Role role, Pageable pageable);
    
    Page<User> findByRole(Role role, Pageable pageable);
    
    // Statistics methods
    long countByRole(Role role);
    long countByEnabled(boolean enabled);
    
    @Query("SELECT COUNT(u) FROM User u WHERE u.createdAt >= :startDate")
    long countUsersCreatedAfter(@Param("startDate") java.time.LocalDate startDate);
}
