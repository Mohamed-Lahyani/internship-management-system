package com.iit.internship.controller.rest;

import com.iit.internship.dto.AffectationDto;
import com.iit.internship.dto.MotifDto;
import com.iit.internship.dto.StageDto;
import com.iit.internship.dto.StageRequete;
import com.iit.internship.service.IEncadrementService;
import com.iit.internship.service.IStageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/stages")
public class AdminStageRestController {
    private final IStageService stages;
    private final IEncadrementService encadrements;
    private final LecteurStage lecteur;

    public AdminStageRestController(IStageService stages, IEncadrementService encadrements,
                                    LecteurStage lecteur) {
        this.stages = stages;
        this.encadrements = encadrements;
        this.lecteur = lecteur;
    }

    @GetMapping
    public List<StageDto> liste() {
        return stages.lister().stream().map(lecteur::resume).toList();
    }

    @GetMapping("/{id}")
    public StageDto detail(@PathVariable UUID id) {
        return lecteur.resume(stages.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StageDto ajouter(@Valid @RequestBody StageRequete demande) {
        return lecteur.resume(stages.creer(demande.versService()));
    }

    @PostMapping("/{id}/affecter")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void affecter(@PathVariable UUID id, @Valid @RequestBody AffectationDto demande) {
        encadrements.affecter(id, demande.enseignantId());
    }

    @PostMapping("/{id}/demarrer")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void demarrer(@PathVariable UUID id) {
        stages.demarrer(id);
    }

    @PostMapping("/{id}/annuler")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void annuler(@PathVariable UUID id, @Valid @RequestBody MotifDto motif) {
        stages.annuler(id, motif.texte());
    }
}
