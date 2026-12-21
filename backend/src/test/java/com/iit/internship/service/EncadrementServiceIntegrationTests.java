package com.iit.internship.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.model.AffectationEncadrement;
import com.iit.internship.model.Stage;
import com.iit.internship.model.StatutStage;
import com.iit.internship.repository.AffectationEncadrementRepository;
import com.iit.internship.repository.EntrepriseRepository;
import com.iit.internship.repository.StageRepository;
import com.iit.internship.repository.UtilisateurRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.support.TransactionTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class EncadrementServiceIntegrationTests {

    @Autowired
    private IEncadrementService encadrementService;
    @Autowired
    private IStageService stageService;
    @Autowired
    private ICompteService compteService;
    @Autowired
    private IEntrepriseService entrepriseService;
    @Autowired
    private AffectationEncadrementRepository affectationRepository;
    @Autowired
    private StageRepository stageRepository;
    @Autowired
    private EntrepriseRepository entrepriseRepository;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private TransactionTemplate transaction;
    @Autowired
    private Clock horloge;

    private UUID stageId;
    private UUID leilaId;
    private UUID karimId;

    @BeforeEach
    void preparer() {
        UUID etudiantId = compteService.creerEtudiant(new NouvelEtudiant(
                "E001", "Ben Ali", "Sami", "sami@iit.tn", "motdepasse", "3e année", "GLID")).getId();
        leilaId = enseignant("P001", "Leila");
        karimId = enseignant("P002", "Karim");
        UUID entrepriseId = entrepriseService.creer(new NouvelleEntreprise(
                "Sofrecom", "Tunis", "Informatique", "Centre-ville", "contact@sofrecom.tn", "71000000")).getId();
        LocalDate debut = LocalDate.now(horloge);
        stageId = stageService.creer(new NouveauStage("Application de suivi", "Développement Spring Boot",
                debut, debut.plusMonths(4), etudiantId, entrepriseId)).getId();
    }

    @AfterEach
    void vider() {
        affectationRepository.deleteAll();
        stageRepository.deleteAll();
        entrepriseRepository.deleteAll();
        utilisateurRepository.deleteAll();
    }

    @Test
    void affecteUnEncadrantQuiVoitAlorsLeStage() {
        encadrementService.affecter(stageId, leilaId);

        assertThat(encadrantActif()).isEqualTo(leilaId);
        assertThat(encadrementService.listerStagesEncadres(leilaId))
                .extracting(stage -> stage.getEtudiant().getNom()).containsExactly("Ben Ali");
        assertThat(encadrementService.listerStagesEncadres(karimId)).isEmpty();
    }

    @Test
    void reaffecteEnGardantLHistorique() {
        encadrementService.affecter(stageId, leilaId);
        encadrementService.affecter(stageId, karimId);

        assertThat(encadrantActif()).isEqualTo(karimId);
        assertThat(encadrementService.historique(stageId)).hasSize(2)
                .filteredOn(AffectationEncadrement::estActive).hasSize(1);
        assertThat(encadrementService.listerStagesEncadres(leilaId)).isEmpty();
    }

    @Test
    void uneErreurAnnuleTouteLaReaffectation() {
        encadrementService.affecter(stageId, leilaId);

        assertThatThrownBy(() -> transaction.executeWithoutResult(statut -> {
            encadrementService.affecter(stageId, karimId);
            throw new IllegalStateException("Panne simulée");
        })).isInstanceOf(IllegalStateException.class);

        assertThat(encadrantActif()).isEqualTo(leilaId);
        assertThat(encadrementService.historique(stageId)).hasSize(1);
    }

    @Test
    void refuseLeMemeEncadrantDeuxFois() {
        encadrementService.affecter(stageId, leilaId);

        assertThatThrownBy(() -> encadrementService.affecter(stageId, leilaId))
                .isInstanceOf(RegleMetierException.class);
        assertThat(encadrementService.trouverActive(stageId)).isPresent();
    }

    @Test
    void refuseUnEnseignantDesactiveOuUnStageAnnule() {
        compteService.desactiver(leilaId);
        assertThatThrownBy(() -> encadrementService.affecter(stageId, leilaId))
                .isInstanceOf(RegleMetierException.class);

        stageService.annuler(stageId, "Désistement");
        assertThatThrownBy(() -> encadrementService.affecter(stageId, karimId))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void demarreLeStageSeulementAvecUnEncadrant() {
        assertThatThrownBy(() -> stageService.demarrer(stageId))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("encadrant");

        encadrementService.affecter(stageId, leilaId);
        stageService.demarrer(stageId);

        Stage stage = stageService.trouver(stageId);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_COURS);
    }

    private UUID encadrantActif() {
        return encadrementService.trouverActive(stageId).orElseThrow().getEnseignant().getId();
    }

    private UUID enseignant(String matricule, String prenom) {
        return compteService.creerEnseignant(new NouvelEnseignant(matricule, "Trabelsi", prenom,
                prenom + "@iit.tn", "motdepasse", "Maître assistant")).getId();
    }
}
