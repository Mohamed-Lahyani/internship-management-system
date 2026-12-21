package com.iit.internship.service;

import com.iit.internship.model.Stage;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public interface IStageService {

    Stage creer(@Valid NouveauStage demande);

    Stage trouver(UUID id);

    List<Stage> lister();

    List<Stage> listerParEtudiant(UUID etudiantId);

    void demarrer(UUID id);

    void annuler(UUID id, @NotBlank @Size(max = 300) String motif);
}
