package com.iit.internship.dto;

import com.iit.internship.service.NouveauStage;
import java.time.LocalDate;
import java.util.UUID;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en NouveauStage pour le service. */
public record StageRequete(
        @NotBlank @Size(max = 150) String sujet,
        @NotBlank @Size(max = 2000) String description,
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull UUID etudiantId,
        @NotNull UUID entrepriseId) {

    public NouveauStage versService() {
        return new NouveauStage(sujet, description, dateDebut, dateFin, etudiantId, entrepriseId);
    }
}
