package com.iit.internship.controller.mvc;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.service.*;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/stages")
public class AdminStageController {
    private final IStageService stages;
    private final IEncadrementService encadrements;
    private final ICompteService comptes;
    private final IEntrepriseService entreprises;

    public AdminStageController(IStageService stages, IEncadrementService encadrements,
                                ICompteService comptes, IEntrepriseService entreprises) {
        this.stages = stages;
        this.encadrements = encadrements;
        this.comptes = comptes;
        this.entreprises = entreprises;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("stages", stages.lister());
        return "admin/stages";
    }

    @GetMapping("/ajouter")
    public String formulaire(Model model) {
        model.addAttribute("stageForm", new StageForm());
        return afficherFormulaire(model);
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute StageForm f, BindingResult erreurs, Model model) {
        if (!erreurs.hasErrors()) {
            try {
                stages.creer(new NouveauStage(f.getSujet(), f.getDescription(), f.getDateDebut(),
                        f.getDateFin(), f.getEtudiantId(), f.getEntrepriseId()));
                return "redirect:/admin/stages";
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return afficherFormulaire(model);
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable UUID id, Model model) {
        model.addAttribute("stage", stages.trouver(id));
        model.addAttribute("affectation", encadrements.trouverActive(id).orElse(null));
        model.addAttribute("enseignants",
                comptes.listerEnseignants().stream().filter(e -> e.isActif()).toList());
        return "admin/stage-detail";
    }

    @PostMapping("/{id}/affecter")
    public String affecter(@PathVariable UUID id, @RequestParam UUID enseignantId,
                           RedirectAttributes message) {
        try {
            encadrements.affecter(id, enseignantId);
        } catch (RegleMetierException e) {
            message.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/demarrer")
    public String demarrer(@PathVariable UUID id, RedirectAttributes message) {
        try {
            stages.demarrer(id);
        } catch (RegleMetierException e) {
            message.addFlashAttribute("erreur", e.getMessage());
        }
        return "redirect:/admin/stages/" + id;
    }

    @PostMapping("/{id}/annuler")
    public String annuler(@PathVariable UUID id, @RequestParam String motif,
                          RedirectAttributes message) {
        if (motif.isBlank() || motif.length() > 300) {
            message.addFlashAttribute("erreur", "Le motif est obligatoire (300 caractères maximum).");
        } else {
            try {
                stages.annuler(id, motif);
            } catch (RegleMetierException e) {
                message.addFlashAttribute("erreur", e.getMessage());
            }
        }
        return "redirect:/admin/stages/" + id;
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public String introuvable(RessourceIntrouvableException e) {
        return e.getMessage();
    }

    private String afficherFormulaire(Model model) {
        model.addAttribute("etudiants",
                comptes.listerEtudiants().stream().filter(e -> e.isActif()).toList());
        model.addAttribute("entreprises",
                entreprises.lister().stream().filter(e -> e.isActif()).toList());
        return "admin/stage-form";
    }
}