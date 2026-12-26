package com.iit.internship.dto;

import jakarta.validation.constraints.*;

/** Motif d annulation : 300 caractères, comme dans l interface SSR. */
public record MotifDto(@NotBlank @Size(max = 300) String texte) {
}
