package com.iit.internship.repository;

import com.iit.internship.model.Observation;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ObservationRepository extends JpaRepository<Observation, UUID> {

    @EntityGraph(attributePaths = "suivi.affectation.enseignant")
    List<Observation> findBySuiviAffectationStageIdOrderByDateCreationDesc(UUID stageId);
}
