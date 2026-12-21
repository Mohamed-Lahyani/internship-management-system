package com.iit.internship.service;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NouvelEtudiant(
        @NotBlank @Size(max = 20) String matricule,
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Email @Size(max = 120) String email,
        @NotNull @Size(min = 8, max = 72) String motDePasse,
        @NotBlank @Size(max = 30) String niveau,
        @NotBlank @Size(max = 80) String specialite) {
}
