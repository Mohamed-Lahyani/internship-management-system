package com.iit.internship.repository;

import com.iit.internship.model.Stage;
import com.iit.internship.model.StatutStage;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StageRepository extends JpaRepository<Stage, UUID> {

    boolean existsByEtudiantIdAndStatutIn(UUID etudiantId, Collection<StatutStage> statuts);

    @Override
    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    Optional<Stage> findById(UUID id);

    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    List<Stage> findAllByOrderByDateDebutDesc();

    @EntityGraph(attributePaths = {"etudiant", "entreprise"})
    List<Stage> findByEtudiantIdOrderByDateDebutDesc(UUID etudiantId);
}
