package com.iit.internship.dto;

import com.iit.internship.service.NouvelEtudiant;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en NouvelEtudiant pour le service. */
public record EtudiantRequete(
        @NotBlank @Size(max = 20) String matricule,
        @NotBlank @Size(max = 50) String nom,
        @NotBlank @Size(max = 50) String prenom,
        @NotBlank @Email @Size(max = 120) String email,
        @NotNull @Size(min = 8, max = 72) String motDePasse,
        @NotBlank @Size(max = 30) String niveau,
        @NotBlank @Size(max = 80) String specialite) {

    public NouvelEtudiant versService() {
        return new NouvelEtudiant(matricule, nom, prenom, email, motDePasse, niveau, specialite);
    }
}
