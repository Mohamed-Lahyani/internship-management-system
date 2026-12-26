package com.iit.internship.controller.mvc;

import com.iit.internship.service.IStatistiqueService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminStatistiqueController {
    private final IStatistiqueService service;

    public AdminStatistiqueController(IStatistiqueService service) {
        this.service = service;
    }

    @GetMapping("/admin/statistiques")
    public String statistiques(Model model) {
        var stats = service.calculer();
        model.addAttribute("stats", stats);

        model.addAttribute("statuts",
                stats.stagesParStatut().keySet().stream().map(Enum::name).toList());
        model.addAttribute("totauxStatuts",
                java.util.List.copyOf(stats.stagesParStatut().values()));

        model.addAttribute("entreprises",
                stats.stagesParEntreprise().stream().map(r -> r.libelle()).toList());
        model.addAttribute("totauxEntreprises",
                stats.stagesParEntreprise().stream().map(r -> r.nombre()).toList());

        model.addAttribute("encadrants",
                stats.stagesParEncadrant().stream().map(r -> r.libelle()).toList());
        model.addAttribute("totauxEncadrants",
                stats.stagesParEncadrant().stream().map(r -> r.nombre()).toList());

        return "admin/statistiques";
    }
}