package com.iit.internship.controller.rest;

import com.iit.internship.dto.LivrableDto;
import com.iit.internship.dto.LivrableRequete;
import com.iit.internship.dto.ProgressionDto;
import com.iit.internship.dto.ProgressionRequete;
import com.iit.internship.security.UtilisateurConnecte;
import com.iit.internship.service.IProgressionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/etudiant/stages/{stageId}")
public class EtudiantProgressionRestController {
    private final IProgressionService service;

    public EtudiantProgressionRestController(IProgressionService service) {
        this.service = service;
    }

    @PostMapping("/progressions")
    @ResponseStatus(HttpStatus.CREATED)
    public ProgressionDto declarer(@PathVariable UUID stageId, @Valid @RequestBody ProgressionRequete demande,
                                   @AuthenticationPrincipal UtilisateurConnecte moi) {
        return ProgressionDto.de(service.declarer(moi.getId(), demande.versService(stageId)));
    }

    @PostMapping("/progressions/{id}/livrables")
    @ResponseStatus(HttpStatus.CREATED)
    public LivrableDto deposer(@PathVariable UUID id, @Valid @RequestBody LivrableRequete demande,
                               @AuthenticationPrincipal UtilisateurConnecte moi) {
        return LivrableDto.de(service.deposerLivrable(moi.getId(), demande.versService(id)));
    }
}
