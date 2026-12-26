package com.iit.internship.controller.rest;

import com.iit.internship.service.IStatistiqueService;
import com.iit.internship.service.Statistiques;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
public class AdminStatistiqueRestController {
    private final IStatistiqueService service;

    public AdminStatistiqueRestController(IStatistiqueService service) {
        this.service = service;
    }

    @GetMapping("/api/admin/statistiques")
    public Statistiques statistiques() {
        return service.calculer();
    }
}
