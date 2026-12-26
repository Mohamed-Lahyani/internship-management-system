package com.iit.internship.controller.mvc;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.model.Enseignant;
import com.iit.internship.service.ICompteService;
import com.iit.internship.service.NouvelEnseignant;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@Controller
@RequestMapping("/admin/enseignants")
public class AdminEnseignantController {
    private final ICompteService service;

    public AdminEnseignantController(ICompteService service) {
        this.service = service;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("enseignants", service.listerEnseignants());
        return "admin/enseignants";
    }

    @GetMapping("/ajouter")
    public String formulaire(Model model) {
        model.addAttribute("enseignantForm", new EnseignantForm());
        return "admin/enseignant-form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute EnseignantForm f, BindingResult erreurs) {
        if (!erreurs.hasErrors()) {
            try {
                service.creerEnseignant(new NouvelEnseignant(f.getMatricule(), f.getNom(), f.getPrenom(),
                        f.getEmail(), f.getMotDePasse(), f.getGrade()));
                return "redirect:/admin/enseignants";
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return "admin/enseignant-form";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable UUID id, Model model) {
        Enseignant enseignant = trouver(id);
        ProfilForm form = new ProfilForm();
        form.setNom(enseignant.getNom());
        form.setPrenom(enseignant.getPrenom());
        model.addAttribute("profilForm", form);
        model.addAttribute("enseignant", enseignant);
        return "admin/enseignant-modifier";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable UUID id, @Valid @ModelAttribute ProfilForm profilForm,
                           BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            model.addAttribute("enseignant", trouver(id));
            return "admin/enseignant-modifier";
        }
        service.modifierProfil(id, profilForm.getNom(), profilForm.getPrenom());
        return "redirect:/admin/enseignants";
    }

    @PostMapping("/{id}/etat")
    public String changerEtat(@PathVariable UUID id, @RequestParam boolean actif) {
        if (actif) service.reactiver(id);
        else service.desactiver(id);
        return "redirect:/admin/enseignants";
    }

    private Enseignant trouver(UUID id) {
        return service.listerEnseignants().stream()
                .filter(e -> e.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}