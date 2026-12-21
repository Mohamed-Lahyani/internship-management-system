package com.iit.internship.service;

import com.iit.internship.model.TypeObservation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record NouvelleObservation(
        @NotNull UUID suiviId,
        @NotNull TypeObservation type,
        @NotBlank @Size(max = 2000) String contenu) {
}
