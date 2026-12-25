package com.iit.internship.controller.mvc;

import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.IProgressionService;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/enseignant/stages/{stageId}/progressions/{id}")
public class EnseignantProgressionController {
    private final IProgressionService service;

    public EnseignantProgressionController(IProgressionService service) {
        this.service = service;
    }

    @PostMapping("/valider")
    public String valider(@PathVariable UUID stageId, @PathVariable UUID id,
            @RequestParam String commentaire,
            @AuthenticationPrincipal UtilisateurConnecte moi, RedirectAttributes message) {
        return ActionWeb.executer(stageId, message,
                () -> service.valider(moi.getId(), id, commentaire));
    }

    @PostMapping("/refuser")
    public String refuser(@PathVariable UUID stageId, @PathVariable UUID id,
            @RequestParam String commentaire,
            @AuthenticationPrincipal UtilisateurConnecte moi, RedirectAttributes message) {
        return ActionWeb.executer(stageId, message,
                () -> service.refuser(moi.getId(), id, commentaire));
    }
}