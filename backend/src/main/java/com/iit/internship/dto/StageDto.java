package com.iit.internship.dto;

import com.iit.internship.model.*;
import java.time.LocalDate;
import java.util.UUID;

public record StageDto(UUID id, String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
                       StatutStage statut, String motifAnnulation, String etudiant, String entreprise,
                       String encadrant) {
    public static StageDto de(Stage s, String encadrant) {
        return new StageDto(s.getId(), s.getSujet(), s.getDescription(), s.getDateDebut(), s.getDateFin(),
                s.getStatut(), s.getMotifAnnulation(),
                s.getEtudiant().getPrenom() + " " + s.getEtudiant().getNom(),
                s.getEntreprise().getRaisonSociale(), encadrant);
    }
}
