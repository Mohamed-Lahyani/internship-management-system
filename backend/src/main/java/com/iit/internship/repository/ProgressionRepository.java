package com.iit.internship.repository;

import com.iit.internship.model.EtapeStage;
import com.iit.internship.model.Progression;
import com.iit.internship.model.StatutProgression;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgressionRepository extends JpaRepository<Progression, UUID> {

    boolean existsByStageIdAndEtapeAndStatutIn(
            UUID stageId, EtapeStage etape, Collection<StatutProgression> statuts);

    long countByStageIdAndStatut(UUID stageId, StatutProgression statut);

    List<Progression> findByStageIdOrderByDateDeclaration(UUID stageId);
}
