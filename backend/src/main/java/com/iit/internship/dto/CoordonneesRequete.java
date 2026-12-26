package com.iit.internship.dto;

import com.iit.internship.service.CoordonneesEntreprise;
import jakarta.validation.constraints.*;

/** Corps JSON reçu ; transformé en CoordonneesEntreprise pour le service. */
public record CoordonneesRequete(
        @NotBlank @Size(max = 200) String adresse,
        @NotBlank @Email @Size(max = 120) String email,
        @NotBlank @Size(max = 20) String telephone) {

    public CoordonneesEntreprise versService() {
        return new CoordonneesEntreprise(adresse, email, telephone);
    }
}
