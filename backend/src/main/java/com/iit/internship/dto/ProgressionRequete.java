package com.iit.internship.dto;

import com.iit.internship.service.NouvelleProgression;
import com.iit.internship.model.EtapeStage;
import java.util.UUID;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en NouvelleProgression pour le service. */
public record ProgressionRequete(
        @NotNull EtapeStage etape,
        @NotBlank @Size(max = 2000) String description,
        @Min(0) @Max(100) int pourcentage) {

    public NouvelleProgression versService(UUID stageId) {
        return new NouvelleProgression(stageId, etape, description, pourcentage);
    }
}
