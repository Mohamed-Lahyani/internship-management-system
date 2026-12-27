package com.iit.internship.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;

/** Prépare et supprime les données communes aux tests d'intégration. */
@TestComponent
public class DonneesDeTest {

    private final ICompteService compteService;
    private final IEntrepriseService entrepriseService;
    private final IStageService stageService;
    private final JdbcTemplate jdbcTemplate;
    private final Clock horloge;

    DonneesDeTest(ICompteService compteService, IEntrepriseService entrepriseService,
                  IStageService stageService, JdbcTemplate jdbcTemplate, Clock horloge) {
        this.compteService = compteService;
        this.entrepriseService = entrepriseService;
        this.stageService = stageService;
        this.jdbcTemplate = jdbcTemplate;
        this.horloge = horloge;
    }

    public UUID enseignant(String matricule, String prenom) {
        return compteService.creerEnseignant(new NouvelEnseignant(matricule, "Trabelsi", prenom,
                prenom + "@iit.tn", "motdepasse", "Maître assistant")).getId();
    }

    public UUID stage() {
        UUID etudiantId = compteService.creerEtudiant(new NouvelEtudiant(
                "E001", "Ben Ali", "Sami", "sami@iit.tn", "motdepasse", "3e année", "GLID")).getId();
        UUID entrepriseId = entrepriseService.creer(new NouvelleEntreprise(
                "Sofrecom", "Tunis", "Informatique", "Centre-ville", "contact@sofrecom.tn", "71000000")).getId();
        LocalDate debut = LocalDate.now(horloge);
        return stageService.creer(new NouveauStage("Application de suivi", "Développement Spring Boot",
                debut, debut.plusMonths(4), etudiantId, entrepriseId)).getId();
    }

    public void vider() {
        jdbcTemplate.execute("TRUNCATE TABLE utilisateur, entreprise CASCADE");
    }
}
