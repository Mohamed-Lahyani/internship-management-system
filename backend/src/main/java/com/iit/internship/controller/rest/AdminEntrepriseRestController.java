package com.iit.internship.controller.rest;

import com.iit.internship.dto.CoordonneesRequete;
import com.iit.internship.dto.EntrepriseDto;
import com.iit.internship.dto.EntrepriseRequete;
import com.iit.internship.service.IEntrepriseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/admin/entreprises")
public class AdminEntrepriseRestController {
    private final IEntrepriseService service;

    public AdminEntrepriseRestController(IEntrepriseService service) {
        this.service = service;
    }

    @GetMapping
    public List<EntrepriseDto> liste() {
        return service.lister().stream().map(EntrepriseDto::de).toList();
    }

    @GetMapping("/{id}")
    public EntrepriseDto trouver(@PathVariable UUID id) {
        return EntrepriseDto.de(service.trouver(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntrepriseDto ajouter(@Valid @RequestBody EntrepriseRequete demande) {
        return EntrepriseDto.de(service.creer(demande.versService()));
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void modifier(@PathVariable UUID id, @Valid @RequestBody CoordonneesRequete demande) {
        service.modifierCoordonnees(id, demande.versService());
    }

    @PutMapping("/{id}/etat")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changerEtat(@PathVariable UUID id, @RequestParam boolean actif) {
        if (actif) service.reactiver(id);
        else service.desactiver(id);
    }
}
