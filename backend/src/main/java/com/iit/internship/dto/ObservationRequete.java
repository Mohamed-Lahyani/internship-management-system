package com.iit.internship.dto;

import com.iit.internship.service.NouvelleObservation;
import com.iit.internship.model.TypeObservation;
import java.util.UUID;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en NouvelleObservation pour le service. */
public record ObservationRequete(
        @NotNull TypeObservation type,
        @NotBlank @Size(max = 2000) String contenu) {

    public NouvelleObservation versService(UUID suiviId) {
        return new NouvelleObservation(suiviId, type, contenu);
    }
}
