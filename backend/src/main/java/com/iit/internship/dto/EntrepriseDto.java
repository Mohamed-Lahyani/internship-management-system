package com.iit.internship.dto;

import com.iit.internship.model.Entreprise;
import java.util.UUID;

public record EntrepriseDto(UUID id, String raisonSociale, String ville, String secteurActivite,
                            String adresse, String email, String telephone, boolean actif) {
    public static EntrepriseDto de(Entreprise e) {
        return new EntrepriseDto(e.getId(), e.getRaisonSociale(), e.getVille(), e.getSecteurActivite(),
                e.getAdresse(), e.getEmail(), e.getTelephone(), e.isActif());
    }
}
