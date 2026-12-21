package com.iit.internship.repository;

import com.iit.internship.model.AffectationEncadrement;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AffectationEncadrementRepository extends JpaRepository<AffectationEncadrement, UUID> {

    boolean existsByStageIdAndDateFinIsNull(UUID stageId);

    boolean existsByStageIdAndEnseignantIdAndDateFinIsNull(UUID stageId, UUID enseignantId);

    @EntityGraph(attributePaths = "enseignant")
    Optional<AffectationEncadrement> findByStageIdAndDateFinIsNull(UUID stageId);

    @EntityGraph(attributePaths = "enseignant")
    List<AffectationEncadrement> findByStageIdOrderByDateAffectation(UUID stageId);

    @EntityGraph(attributePaths = {"stage.etudiant", "stage.entreprise"})
    List<AffectationEncadrement> findByEnseignantIdAndDateFinIsNullOrderByStageDateDebutDesc(UUID enseignantId);
}
