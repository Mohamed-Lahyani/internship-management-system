package com.iit.internship.controller.mvc;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.service.ICompteService;
import com.iit.internship.service.NouvelEtudiant;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/etudiants")
public class AdminEtudiantController {
    private final ICompteService service;

    public AdminEtudiantController(ICompteService service) {
        this.service = service;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("etudiants", service.listerEtudiants());
        return "admin/etudiants";
    }

    @GetMapping("/ajouter")
    public String formulaire(Model model) {
        model.addAttribute("etudiantForm", new EtudiantForm());
        return "admin/etudiant-form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute EtudiantForm f, BindingResult erreurs) {
        if (!erreurs.hasErrors()) {
            try {
                service.creerEtudiant(new NouvelEtudiant(f.getMatricule(), f.getNom(), f.getPrenom(),
                        f.getEmail(), f.getMotDePasse(), f.getNiveau(), f.getSpecialite()));
                return "redirect:/admin/etudiants";
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return "admin/etudiant-form";
    }

    @PostMapping("/{id}/profil")
    public String modifier(@PathVariable UUID id, @RequestParam String nom, @RequestParam String prenom) {
        service.modifierProfil(id, nom, prenom);
        return "redirect:/admin/etudiants";
    }

    @PostMapping("/{id}/etat")
    public String changerEtat(@PathVariable UUID id, @RequestParam boolean actif) {
        if (actif) service.reactiver(id);
        else service.desactiver(id);
        return "redirect:/admin/etudiants";
    }

    private String afficher(Model model) {
        model.addAttribute("etudiants", service.listerEtudiants());
        return "admin/etudiants";
    }

    @GetMapping("/{id}/modifier")
public String formulaireModification(@PathVariable UUID id, Model model) {
    var etudiant = trouver(id);
    ProfilForm form = new ProfilForm();
    form.setNom(etudiant.getNom());
    form.setPrenom(etudiant.getPrenom());
    model.addAttribute("profilForm", form);
    model.addAttribute("etudiant", etudiant);
    return "admin/etudiant-modifier";
}

@PostMapping("/{id}/modifier")
public String modifier(@PathVariable UUID id, @Valid @ModelAttribute ProfilForm profilForm,
                       BindingResult erreurs, Model model) {
    if (erreurs.hasErrors()) {
        model.addAttribute("etudiant", trouver(id));
        return "admin/etudiant-modifier";
    }
    service.modifierProfil(id, profilForm.getNom(), profilForm.getPrenom());
    return "redirect:/admin/etudiants";
}

private com.iit.internship.model.Etudiant trouver(UUID id) {
    return service.listerEtudiants().stream()
            .filter(e -> e.getId().equals(id))
            .findFirst()
            .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.NOT_FOUND));
}
}