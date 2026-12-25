package com.iit.internship.controller.mvc;

import com.iit.internship.model.*;
import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.*;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/etudiant/stages")
public class EtudiantStageController {
    private final IStageService stages;
    private final IEncadrementService encadrements;
    private final ISuiviService suivis;
    private final IProgressionService progressions;

    public EtudiantStageController(IStageService stages, IEncadrementService encadrements,
                                   ISuiviService suivis, IProgressionService progressions) {
        this.stages = stages;
        this.encadrements = encadrements;
        this.suivis = suivis;
        this.progressions = progressions;
    }

    @GetMapping
    public String liste(@AuthenticationPrincipal UtilisateurConnecte moi, Model model) {
        model.addAttribute("stages", stages.listerParEtudiant(moi.getId()));
        return "etudiant/stages";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable UUID id, @AuthenticationPrincipal UtilisateurConnecte moi,
                         Model model) {
        // Un étudiant ne peut ouvrir que ses propres stages.
        Stage stage = stages.listerParEtudiant(moi.getId()).stream()
                .filter(s -> s.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("stage", stage);
        model.addAttribute("affectation", encadrements.trouverActive(id).orElse(null));
        model.addAttribute("reunions", suivis.listerSuivis(id));
        model.addAttribute("observations", suivis.listerObservations(id));
        model.addAttribute("progressions", progressions.listerProgressions(id));
        model.addAttribute("livrables", progressions.listerLivrables(id));
        model.addAttribute("etapes", EtapeStage.values());
        model.addAttribute("types", TypeLivrable.values());
        return "etudiant/stage-detail";
    }
}