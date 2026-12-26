package com.iit.internship.dto;

import com.iit.internship.service.NouvelleEntreprise;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en NouvelleEntreprise pour le service. */
public record EntrepriseRequete(
        @NotBlank @Size(max = 100) String raisonSociale,
        @NotBlank @Size(max = 60) String ville,
        @NotBlank @Size(max = 80) String secteurActivite,
        @NotBlank @Size(max = 200) String adresse,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(max = 20) String telephone) {

    public NouvelleEntreprise versService() {
        return new NouvelleEntreprise(raisonSociale, ville, secteurActivite, adresse, email, telephone);
    }
}
