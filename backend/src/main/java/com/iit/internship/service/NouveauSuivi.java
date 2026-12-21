package com.iit.internship.service;

import com.iit.internship.model.ModeSuivi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.UUID;

public record NouveauSuivi(
        @NotNull UUID stageId,
        @NotNull LocalDateTime dateHeure,
        @NotNull ModeSuivi mode,
        @NotBlank @Size(max = 500) String ordreDuJour) {
}
