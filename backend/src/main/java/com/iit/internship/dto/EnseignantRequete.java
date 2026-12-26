package com.iit.internship.dto;

import com.iit.internship.service.NouvelEnseignant;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en NouvelEnseignant pour le service. */
public record EnseignantRequete(
        @NotBlank @Size(max = 20) String matricule,
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Email @Size(max = 120) String email,
        @NotNull @Size(min = 8, max = 72) String motDePasse,
        @NotBlank @Size(max = 50) String grade) {

    public NouvelEnseignant versService() {
        return new NouvelEnseignant(matricule, nom, prenom, email, motDePasse, grade);
    }
}
