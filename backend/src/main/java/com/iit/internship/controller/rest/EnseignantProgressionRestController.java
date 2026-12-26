package com.iit.internship.controller.rest;

import com.iit.internship.dto.CommentaireDto;
import com.iit.internship.dto.TexteDto;
import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.IProgressionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/enseignant/stages/{stageId}/progressions/{id}")
public class EnseignantProgressionRestController {
    private final IProgressionService service;

    public EnseignantProgressionRestController(IProgressionService service) {
        this.service = service;
    }

    @PostMapping("/valider")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void valider(@PathVariable UUID id, @Valid @RequestBody CommentaireDto commentaire,
                        @AuthenticationPrincipal UtilisateurConnecte moi) {
        service.valider(moi.getId(), id, commentaire.texte());
    }

    @PostMapping("/refuser")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void refuser(@PathVariable UUID id, @Valid @RequestBody TexteDto motif,
                        @AuthenticationPrincipal UtilisateurConnecte moi) {
        service.refuser(moi.getId(), id, motif.texte());
    }
}
