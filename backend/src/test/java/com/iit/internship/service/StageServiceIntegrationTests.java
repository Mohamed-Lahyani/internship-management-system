package com.iit.internship.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.model.Stage;
import com.iit.internship.model.StatutStage;
import com.iit.internship.repository.EntrepriseRepository;
import com.iit.internship.repository.StageRepository;
import com.iit.internship.repository.UtilisateurRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class StageServiceIntegrationTests {

    @Autowired
    private IStageService stageService;
    @Autowired
    private ICompteService compteService;
    @Autowired
    private IEntrepriseService entrepriseService;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private EntrepriseRepository entrepriseRepository;
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private UUID etudiantId;
    private UUID entrepriseId;

    @BeforeEach
    void preparer() {
        etudiantId = compteService.creerEtudiant(new NouvelEtudiant(
                "E001", "Ben Ali", "Sami", "sami@iit.tn", "motdepasse", "3e année", "GLID")).getId();
        entrepriseId = entrepriseService.creer(new NouvelleEntreprise(
                "Sofrecom", "Tunis", "Informatique", "Centre-ville", "contact@sofrecom.tn", "71000000")).getId();
    }

    @AfterEach
    void vider() {
        stageRepository.deleteAll();
        entrepriseRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void creeUnStagePlanifieEtChargeSesRelations() {
        UUID id = stageService.creer(demande()).getId();

        Stage relu = stageService.trouver(id);

        assertThat(relu.getStatut()).isEqualTo(StatutStage.PLANIFIE);
        assertThat(relu.getEtudiant().getNom()).isEqualTo("Ben Ali");
        assertThat(relu.getEntreprise().getRaisonSociale()).isEqualTo("Sofrecom");
        assertThat(stageService.listerParEtudiant(etudiantId)).hasSize(1);
    }

    @Test
    void refuseUnDeuxiemeStageNonTermine() {
        stageService.creer(demande());

        assertThatThrownBy(() -> stageService.creer(demande()))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("déjà un stage");
    }

    @Test
    void accepteUnNouveauStageApresUneAnnulation() {
        UUID premier = stageService.creer(demande()).getId();
        stageService.annuler(premier, "Entreprise indisponible");

        stageService.creer(demande());

        assertThat(stageService.trouver(premier).getMotifAnnulation()).isEqualTo("Entreprise indisponible");
        assertThat(stageService.listerParEtudiant(etudiantId)).extracting(Stage::getStatut)
                .containsExactlyInAnyOrder(StatutStage.ANNULE, StatutStage.PLANIFIE);
    }

    @Test
    void refuseUneEntrepriseDesactivee() {
        entrepriseService.desactiver(entrepriseId);

        assertThatThrownBy(() -> stageService.creer(demande()))
                .isInstanceOf(RegleMetierException.class);
        assertThat(stageRepository.count()).isZero();
    }

    @Test
    void deuxCreationsSimultaneesNeDonnentQuUnSeulStage() throws Exception {
        CyclicBarrier depart = new CyclicBarrier(2);
        Callable<Boolean> creation = () -> {
            depart.await();
            try {
                stageService.creer(demande());
                return true;
            } catch (RegleMetierException | DataIntegrityViolationException refus) {
                return false;
            }
        };

        try (ExecutorService executeur = Executors.newFixedThreadPool(2)) {
            List<Future<Boolean>> resultats = executeur.invokeAll(List.of(creation, creation));
            assertThat(List.of(resultats.get(0).get(), resultats.get(1).get()))
                    .containsExactlyInAnyOrder(true, false);
        }
        assertThat(stageRepository.count()).isEqualTo(1);
    }

    private NouveauStage demande() {
        return new NouveauStage("Application de suivi", "Développement Spring Boot",
                LocalDate.of(2027, 2, 1), LocalDate.of(2027, 6, 30), etudiantId, entrepriseId);
    }
}
