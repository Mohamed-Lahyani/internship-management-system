package com.iit.internship.controller.rest;

import com.iit.internship.dto.StageDetailDto;
import com.iit.internship.dto.StageDto;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.Stage;
import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.IStageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/etudiant/stages")
public class EtudiantStageRestController {
    private final IStageService stages;
    private final LecteurStage lecteur;

    public EtudiantStageRestController(IStageService stages, LecteurStage lecteur) {
        this.stages = stages;
        this.lecteur = lecteur;
    }

    @GetMapping
    public List<StageDto> liste(@AuthenticationPrincipal UtilisateurConnecte moi) {
        return stages.listerParEtudiant(moi.getId()).stream().map(lecteur::resume).toList();
    }

    @GetMapping("/{id}")
    public StageDetailDto detail(@PathVariable UUID id, @AuthenticationPrincipal UtilisateurConnecte moi) {
        // Un étudiant ne peut ouvrir que ses propres stages.
        Stage stage = stages.listerParEtudiant(moi.getId()).stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable."));
        return lecteur.detail(stage);
    }
}
