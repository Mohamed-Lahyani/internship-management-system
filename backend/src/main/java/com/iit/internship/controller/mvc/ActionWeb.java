package com.iit.internship.controller.mvc;

import com.iit.internship.exception.RegleMetierException;
import jakarta.validation.ConstraintViolationException;
import java.util.UUID;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

final class ActionWeb {
    static String executer(UUID stageId, RedirectAttributes message, Runnable action) {
        try {
            action.run();
        } catch (RegleMetierException e) {
            message.addFlashAttribute("erreur", e.getMessage());
        } catch (ConstraintViolationException e) {
            message.addFlashAttribute("erreur", "Vérifiez les champs saisis.");
        }
        return "redirect:/enseignant/stages/" + stageId;
    }
}