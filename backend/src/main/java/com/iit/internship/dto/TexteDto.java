package com.iit.internship.dto;

import jakarta.validation.constraints.*;

/** Un seul texte : motif, commentaire ou compte rendu. */
public record TexteDto(@NotBlank @Size(max = 4000) String texte) {
}
