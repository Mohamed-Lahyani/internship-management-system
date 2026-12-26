package com.iit.internship.controller.rest;

import com.iit.internship.dto.MoiDto;
import com.iit.internship.security.UtilisateurConnecte;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class AccueilRestController {

    /** Équivalent de /espace : Angular choisit la page selon le rôle. */
    @GetMapping("/api/moi")
    public MoiDto moi(@AuthenticationPrincipal UtilisateurConnecte moi) {
        String role = moi.getAuthorities().stream()
                .map(a -> a.getAuthority())
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst().orElse("");
        return new MoiDto(moi.getId(), moi.getNomComplet(), role);
    }
}
