package com.iit.internship.controller.mvc;

import com.iit.internship.model.ModeSuivi;
import com.iit.internship.model.TypeObservation;
import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.*;
import java.time.LocalDateTime;
import java.util.UUID;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/enseignant/stages/{stageId}/reunions")
public class EnseignantSuiviController {
    private final ISuiviService service;

    public EnseignantSuiviController(ISuiviService service) {
        this.service = service;
    }

    @PostMapping
    public String planifier(@PathVariable UUID stageId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dateHeure,
            @RequestParam ModeSuivi mode, @RequestParam String ordreDuJour,
            @AuthenticationPrincipal UtilisateurConnecte moi, RedirectAttributes message) {
        return ActionWeb.executer(stageId, message, () -> service.planifier(moi.getId(),
                new NouveauSuivi(stageId, dateHeure, mode, ordreDuJour)));
    }

    @PostMapping("/{id}/realiser")
    public String realiser(@PathVariable UUID stageId, @PathVariable UUID id,
            @RequestParam String compteRendu,
            @AuthenticationPrincipal UtilisateurConnecte moi, RedirectAttributes message) {
        return ActionWeb.executer(stageId, message,
                () -> service.realiser(moi.getId(), id, compteRendu));
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable UUID stageId, @PathVariable UUID id,
            @AuthenticationPrincipal UtilisateurConnecte moi, RedirectAttributes message) {
        return ActionWeb.executer(stageId, message, () -> service.annuler(moi.getId(), id));
    }

    @PostMapping("/{id}/observations")
    public String observer(@PathVariable UUID stageId, @PathVariable UUID id,
            @RequestParam TypeObservation type, @RequestParam String contenu,
            @AuthenticationPrincipal UtilisateurConnecte moi, RedirectAttributes message) {
        return ActionWeb.executer(stageId, message, () -> service.ajouterObservation(moi.getId(),
                new NouvelleObservation(id, type, contenu)));
    }
}