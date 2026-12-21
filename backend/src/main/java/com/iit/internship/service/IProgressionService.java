package com.iit.internship.service;

import com.iit.internship.model.Livrable;
import com.iit.internship.model.Progression;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

/** Les paramètres etudiantId et enseignantId sont toujours l'utilisateur connecté. */
public interface IProgressionService {

    Progression declarer(UUID etudiantId, @Valid NouvelleProgression demande);

    Livrable deposerLivrable(UUID etudiantId, @Valid NouveauLivrable demande);

    void valider(UUID enseignantId, UUID progressionId, @Size(max = 1000) String commentaire);

    void refuser(UUID enseignantId, UUID progressionId, @NotBlank @Size(max = 1000) String motif);

    List<Progression> listerProgressions(UUID stageId);

    List<Livrable> listerLivrables(UUID stageId);
}
