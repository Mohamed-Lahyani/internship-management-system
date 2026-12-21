package com.iit.internship.service;

import com.iit.internship.model.EtapeStage;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public record NouvelleProgression(
        @NotNull UUID stageId,
        @NotNull EtapeStage etape,
        @NotBlank @Size(max = 2000) String description,
        @Min(0) @Max(100) int pourcentage) {
}
