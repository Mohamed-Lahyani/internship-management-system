package com.iit.internship.dto;

import jakarta.validation.constraints.*;

public record ProfilRequete(@NotBlank @Size(max = 50) String nom, @NotBlank @Size(max = 50) String prenom) {
}
