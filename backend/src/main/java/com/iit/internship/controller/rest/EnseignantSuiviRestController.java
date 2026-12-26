package com.iit.internship.controller.rest;

import com.iit.internship.dto.ObservationDto;
import com.iit.internship.dto.ObservationRequete;
import com.iit.internship.dto.SuiviDto;
import com.iit.internship.dto.SuiviRequete;
import com.iit.internship.dto.TexteDto;
import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.ISuiviService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/enseignant/stages/{stageId}/reunions")
public class EnseignantSuiviRestController {
    private final ISuiviService service;

    public EnseignantSuiviRestController(ISuiviService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SuiviDto planifier(@PathVariable UUID stageId, @Valid @RequestBody SuiviRequete demande,
                              @AuthenticationPrincipal UtilisateurConnecte moi) {
        return SuiviDto.de(service.planifier(moi.getId(), demande.versService(stageId)));
    }

    @PostMapping("/{id}/realiser")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void realiser(@PathVariable UUID id, @Valid @RequestBody TexteDto compteRendu,
                         @AuthenticationPrincipal UtilisateurConnecte moi) {
        service.realiser(moi.getId(), id, compteRendu.texte());
    }

    @PostMapping("/{id}/annuler")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void annuler(@PathVariable UUID id, @AuthenticationPrincipal UtilisateurConnecte moi) {
        service.annuler(moi.getId(), id);
    }

    @PostMapping("/{id}/observations")
    @ResponseStatus(HttpStatus.CREATED)
    public ObservationDto observer(@PathVariable UUID id, @Valid @RequestBody ObservationRequete demande,
                                   @AuthenticationPrincipal UtilisateurConnecte moi) {
        return ObservationDto.de(service.ajouterObservation(moi.getId(), demande.versService(id)));
    }
}
