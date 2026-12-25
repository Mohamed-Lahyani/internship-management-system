package com.iit.internship.controller.mvc;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.model.EtapeStage;
import com.iit.internship.model.TypeLivrable;
import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.*;
import jakarta.validation.ConstraintViolationException;
import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/etudiant/stages/{stageId}")
public class EtudiantProgressionController {
    private final IProgressionService service;

    public EtudiantProgressionController(IProgressionService service) {
        this.service = service;
    }

    @PostMapping("/progressions")
    public String declarer(@PathVariable UUID stageId, @RequestParam EtapeStage etape,
            @RequestParam String description, @RequestParam int pourcentage,
            @AuthenticationPrincipal UtilisateurConnecte moi, RedirectAttributes message) {
        return executer(stageId, message, () -> service.declarer(moi.getId(),
                new NouvelleProgression(stageId, etape, description, pourcentage)));
    }

    @PostMapping("/progressions/{id}/livrables")
    public String deposer(@PathVariable UUID stageId, @PathVariable UUID id,
            @RequestParam String nom, @RequestParam TypeLivrable type, @RequestParam String url,
            @AuthenticationPrincipal UtilisateurConnecte moi, RedirectAttributes message) {
        return executer(stageId, message, () -> service.deposerLivrable(moi.getId(),
                new NouveauLivrable(id, nom, type, url)));
    }

    private String executer(UUID stageId, RedirectAttributes message, Runnable action) {
        try {
            action.run();
        } catch (RegleMetierException e) {
            message.addFlashAttribute("erreur", e.getMessage());
        } catch (ConstraintViolationException e) {
            message.addFlashAttribute("erreur",
                    "Vérifiez les champs : le lien doit commencer par http:// ou https://.");
        }
        return "redirect:/etudiant/stages/" + stageId;
    }
}