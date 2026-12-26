package com.iit.internship.controller.rest;

import com.iit.internship.dto.StageDetailDto;
import com.iit.internship.dto.StageDto;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.Stage;
import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.IEncadrementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/enseignant/stages")
public class EnseignantStageRestController {
    private final IEncadrementService encadrements;
    private final LecteurStage lecteur;

    public EnseignantStageRestController(IEncadrementService encadrements, LecteurStage lecteur) {
        this.encadrements = encadrements;
        this.lecteur = lecteur;
    }

    @GetMapping
    public List<StageDto> liste(@AuthenticationPrincipal UtilisateurConnecte moi) {
        return encadrements.listerStagesEncadres(moi.getId()).stream().map(lecteur::resume).toList();
    }

    @GetMapping("/{id}")
    public StageDetailDto detail(@PathVariable UUID id, @AuthenticationPrincipal UtilisateurConnecte moi) {
        // Un enseignant ne peut ouvrir que ses propres stages.
        Stage stage = encadrements.listerStagesEncadres(moi.getId()).stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Stage introuvable."));
        return lecteur.detail(stage);
    }
}
