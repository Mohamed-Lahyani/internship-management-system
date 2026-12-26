package com.iit.internship.dto;

import com.iit.internship.service.NouveauSuivi;
import com.iit.internship.model.ModeSuivi;
import java.time.LocalDateTime;
import java.util.UUID;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en NouveauSuivi pour le service. */
public record SuiviRequete(
        @NotNull LocalDateTime dateHeure,
        @NotNull ModeSuivi mode,
        @NotBlank @Size(max = 500) String ordreDuJour) {

    public NouveauSuivi versService(UUID stageId) {
        return new NouveauSuivi(stageId, dateHeure, mode, ordreDuJour);
    }
}
