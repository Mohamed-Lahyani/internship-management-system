package com.iit.internship.service;

import com.iit.internship.model.Observation;
import com.iit.internship.model.Suivi;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/** Le paramètre enseignantId est toujours l'enseignant connecté. */
public interface ISuiviService {

    Suivi planifier(UUID enseignantId, @Valid NouveauSuivi demande);

    void realiser(UUID enseignantId, UUID suiviId, @NotBlank @Size(max = 4000) String compteRendu);

    void annuler(UUID enseignantId, UUID suiviId);

    Observation ajouterObservation(UUID enseignantId, @Valid NouvelleObservation demande);

    List<Suivi> listerSuivis(UUID stageId);

    List<Observation> listerObservations(UUID stageId);
}
