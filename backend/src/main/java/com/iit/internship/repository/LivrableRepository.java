package com.iit.internship.repository;

import com.iit.internship.model.Livrable;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LivrableRepository extends JpaRepository<Livrable, UUID> {

    boolean existsByProgressionId(UUID progressionId);

    @EntityGraph(attributePaths = "progression")
    List<Livrable> findByProgressionStageIdOrderByDateDepot(UUID stageId);
}
