package com.iit.internship.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AffectationDto(@NotNull UUID enseignantId) {
}
