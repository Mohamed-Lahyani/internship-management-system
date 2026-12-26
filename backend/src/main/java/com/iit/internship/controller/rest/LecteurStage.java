package com.iit.internship.controller.rest;

import com.iit.internship.dto.*;
import com.iit.internship.model.Stage;
import com.iit.internship.service.IEncadrementService;
import com.iit.internship.service.IProgressionService;
import com.iit.internship.service.ISuiviService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/** Construit les DTO d'un stage (évite de répéter ce code dans trois contrôleurs). */
@org.springframework.stereotype.Component
public class LecteurStage {

    private final IEncadrementService encadrements;
    private final IProgressionService progressions;
    private final ISuiviService suivis;

    public LecteurStage(IEncadrementService encadrements, IProgressionService progressions,
                        ISuiviService suivis) {
        this.encadrements = encadrements;
        this.progressions = progressions;
        this.suivis = suivis;
    }

    public StageDto resume(Stage stage) {
        String encadrant = encadrements.trouverActive(stage.getId())
                .map(a -> a.getEnseignant().getPrenom() + " " + a.getEnseignant().getNom())
                .orElse(null);
        return StageDto.de(stage, encadrant);
    }

    public StageDetailDto detail(Stage stage) {
        UUID id = stage.getId();
        return new StageDetailDto(resume(stage),
                progressions.listerProgressions(id).stream().map(ProgressionDto::de).toList(),
                progressions.listerLivrables(id).stream().map(LivrableDto::de).toList(),
                suivis.listerSuivis(id).stream().map(SuiviDto::de).toList(),
                suivis.listerObservations(id).stream().map(ObservationDto::de).toList());
    }
}
