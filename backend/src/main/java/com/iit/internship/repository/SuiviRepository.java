package com.iit.internship.repository;

import com.iit.internship.model.StatutSuivi;
import com.iit.internship.model.Suivi;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SuiviRepository extends JpaRepository<Suivi, UUID> {

    List<Suivi> findByAffectationStageIdAndStatut(UUID stageId, StatutSuivi statut);

    @EntityGraph(attributePaths = "affectation.enseignant")
    List<Suivi> findByAffectationStageIdOrderByDateHeure(UUID stageId);
}
