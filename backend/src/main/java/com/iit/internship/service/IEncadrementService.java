package com.iit.internship.service;

import com.iit.internship.model.AffectationEncadrement;
import com.iit.internship.model.Stage;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IEncadrementService {

    AffectationEncadrement affecter(UUID stageId, UUID enseignantId);

    Optional<AffectationEncadrement> trouverActive(UUID stageId);

    List<AffectationEncadrement> historique(UUID stageId);

    List<Stage> listerStagesEncadres(UUID enseignantId);
}
