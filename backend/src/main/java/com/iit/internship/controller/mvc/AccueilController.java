package com.iit.internship.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AccueilController {
    @GetMapping("/")
    public String accueil() {
        return "accueil";
    }

    @GetMapping("/espace")
    public String espace(jakarta.servlet.http.HttpServletRequest request) {
        if (request.isUserInRole("ADMIN")) return "redirect:/admin/etudiants";
        if (request.isUserInRole("ENSEIGNANT")) return "redirect:/enseignant/stages";
        return "redirect:/etudiant/stages";
    }
}