package com.iit.internship.repository;

import com.iit.internship.model.Utilisateur;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, UUID> {

    Optional<Utilisateur> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByRolesNom(String nomRole);

    boolean existsByMatricule(String matricule);
}
