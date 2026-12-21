package com.iit.internship.service;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record NouveauStage(
        @NotBlank @Size(max = 150) String sujet,
        @NotBlank @Size(max = 2000) String description,
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull UUID etudiantId,
        @NotNull UUID entrepriseId) {
}
