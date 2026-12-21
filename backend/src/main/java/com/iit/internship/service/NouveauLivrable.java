package com.iit.internship.service;

import com.iit.internship.model.TypeLivrable;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record NouveauLivrable(
        @NotNull UUID progressionId,
        @NotBlank @Size(max = 100) String nom,
        @NotNull TypeLivrable type,
        @NotNull @Size(max = 500)
        @Pattern(regexp = "https?://\\S+", message = "doit commencer par http:// ou https://")
        String url) {
}
