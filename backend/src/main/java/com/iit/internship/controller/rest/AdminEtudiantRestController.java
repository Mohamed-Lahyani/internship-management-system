package com.iit.internship.controller.rest;

import com.iit.internship.dto.ProfilRequete;
import com.iit.internship.dto.UtilisateurDto;
import com.iit.internship.dto.EtudiantRequete;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.service.ICompteService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/etudiants")
public class AdminEtudiantRestController {
    private final ICompteService service;

    public AdminEtudiantRestController(ICompteService service) {
        this.service = service;
    }

    @GetMapping
    public List<UtilisateurDto> liste() {
        return service.listerEtudiants().stream().map(UtilisateurDto::de).toList();
    }

    @GetMapping("/{id}")
    public UtilisateurDto trouver(@PathVariable UUID id) {
        return liste().stream().filter(u -> u.id().equals(id)).findFirst()
                .orElseThrow(() -> new RessourceIntrouvableException("Etudiant introuvable."));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurDto ajouter(@Valid @RequestBody EtudiantRequete demande) {
        return UtilisateurDto.de(service.creerEtudiant(demande.versService()));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void modifier(@PathVariable UUID id, @Valid @RequestBody ProfilRequete profil) {
        service.modifierProfil(id, profil.nom(), profil.prenom());
    }

    @PutMapping("/{id}/etat")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerEtat(@PathVariable UUID id, @RequestParam boolean actif) {
        if (actif) service.reactiver(id);
        else service.desactiver(id);
    }
}
