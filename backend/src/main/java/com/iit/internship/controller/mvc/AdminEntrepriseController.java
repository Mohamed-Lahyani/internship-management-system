package com.iit.internship.controller.mvc;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.service.CoordonneesEntreprise;
import com.iit.internship.service.IEntrepriseService;
import com.iit.internship.service.NouvelleEntreprise;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/entreprises")
public class AdminEntrepriseController {
    private final IEntrepriseService service;

    public AdminEntrepriseController(IEntrepriseService service) {
        this.service = service;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("entreprises", service.lister());
        return "admin/entreprises";
    }

    @GetMapping("/ajouter")
    public String formulaire(Model model) {
        model.addAttribute("entrepriseForm", new EntrepriseForm());
        return "admin/entreprise-form";
    }

    @PostMapping("/ajouter")
    public String ajouter(@Valid @ModelAttribute EntrepriseForm f, BindingResult erreurs) {
        if (!erreurs.hasErrors()) {
            try {
                service.creer(new NouvelleEntreprise(f.getRaisonSociale(), f.getVille(),
                        f.getSecteurActivite(), f.getAdresse(), f.getEmail(), f.getTelephone()));
                return "redirect:/admin/entreprises";
            } catch (RegleMetierException e) {
                erreurs.reject("metier", e.getMessage());
            }
        }
        return "admin/entreprise-form";
    }

    @GetMapping("/{id}/modifier")
    public String formulaireModification(@PathVariable UUID id, Model model) {
        var entreprise = service.trouver(id);
        CoordonneesForm form = new CoordonneesForm();
        form.setAdresse(entreprise.getAdresse());
        form.setEmail(entreprise.getEmail());
        form.setTelephone(entreprise.getTelephone());
        model.addAttribute("coordonneesForm", form);
        model.addAttribute("entreprise", entreprise);
        return "admin/entreprise-modifier";
    }

    @PostMapping("/{id}/modifier")
    public String modifier(@PathVariable UUID id, @Valid @ModelAttribute CoordonneesForm f,
                           BindingResult erreurs, Model model) {
        if (erreurs.hasErrors()) {
            model.addAttribute("entreprise", service.trouver(id));
            return "admin/entreprise-modifier";
        }
        service.modifierCoordonnees(id,
                new CoordonneesEntreprise(f.getAdresse(), f.getEmail(), f.getTelephone()));
        return "redirect:/admin/entreprises";
    }

    @PostMapping("/{id}/etat")
    public String changerEtat(@PathVariable UUID id, @RequestParam boolean actif) {
        if (actif) service.reactiver(id);
        else service.desactiver(id);
        return "redirect:/admin/entreprises";
    }

    @ExceptionHandler(RessourceIntrouvableException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ResponseBody
    public String introuvable(RessourceIntrouvableException e) {
        return e.getMessage();
    }
}