package com.iit.internship.dto;

import com.iit.internship.service.NouveauLivrable;
import com.iit.internship.model.TypeLivrable;
import java.util.UUID;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en NouveauLivrable pour le service. */
public record LivrableRequete(
        @NotBlank @Size(max = 100) String nom,
        @NotNull TypeLivrable type,
        @NotNull @Size(max = 500) @Pattern(regexp = "https?://\\S+", message = "doit commencer par http:// ou https://") String url) {

    public NouveauLivrable versService(UUID progressionId) {
        return new NouveauLivrable(progressionId, nom, type, url);
    }
}
