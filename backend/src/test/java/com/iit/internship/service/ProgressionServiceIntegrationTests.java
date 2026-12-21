package com.iit.internship.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.exception.AccesRefuseException;
import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.model.EtapeStage;
import com.iit.internship.model.ModeSuivi;
import com.iit.internship.model.Progression;
import com.iit.internship.model.StatutProgression;
import com.iit.internship.model.StatutStage;
import com.iit.internship.model.StatutSuivi;
import com.iit.internship.model.TypeLivrable;
import jakarta.validation.ConstraintViolationException;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import({TestcontainersConfiguration.class, DonneesDeTest.class})
class ProgressionServiceIntegrationTests {

    @Autowired
    private IProgressionService progressionService;
    @Autowired
    private IEncadrementService encadrementService;
    @Autowired
    private ISuiviService suiviService;
    @Autowired
    private IStageService stageService;
    @Autowired
    private DonneesDeTest donnees;
    @Autowired
    private Clock horloge;

    private UUID stageId;
    private UUID etudiantId;
    private UUID leilaId;

    @BeforeEach
    void preparer() {
        leilaId = donnees.enseignant("P001", "Leila");
        stageId = donnees.stage();
        etudiantId = stageService.trouver(stageId).getEtudiant().getId();
        encadrementService.affecter(stageId, leilaId);
        stageService.demarrer(stageId);
    }

    @AfterEach
    void vider() {
        donnees.vider();
    }

    @Test
    void validerLesCinqEtapesTermineLeStage() {
        suiviService.planifier(leilaId, new NouveauSuivi(stageId,
                LocalDateTime.now(horloge).plusDays(1), ModeSuivi.EN_LIGNE, "Bilan"));

        for (EtapeStage etape : EtapeStage.values()) {
            assertThat(stageService.trouver(stageId).getStatut()).isEqualTo(StatutStage.EN_COURS);
            progressionService.valider(leilaId, declarerAvecLivrable(etape), null);
        }

        assertThat(stageService.trouver(stageId).getStatut()).isEqualTo(StatutStage.TERMINE);
        assertThat(suiviService.listerSuivis(stageId).getFirst().getStatut()).isEqualTo(StatutSuivi.ANNULE);
        assertThat(progressionService.listerLivrables(stageId)).hasSize(5);
    }

    @Test
    void refuseDeValiderUneEtapeAvantLaPrecedente() {
        UUID conception = declarerAvecLivrable(EtapeStage.CONCEPTION);

        assertThatThrownBy(() -> progressionService.valider(leilaId, conception, null))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("CAHIER_DES_CHARGES");
        assertThat(statuts()).containsExactly(StatutProgression.EN_ATTENTE_VALIDATION);
    }

    @Test
    void refuseDeValiderSansLivrable() {
        UUID id = declarer(EtapeStage.CAHIER_DES_CHARGES);

        assertThatThrownBy(() -> progressionService.valider(leilaId, id, null))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("livrable");
    }

    @Test
    void unRefusResteEnHistoriqueEtPermetUneNouvelleDeclaration() {
        UUID premiere = declarer(EtapeStage.CAHIER_DES_CHARGES);
        assertThatThrownBy(() -> declarer(EtapeStage.CAHIER_DES_CHARGES))
                .isInstanceOf(RegleMetierException.class);

        progressionService.refuser(leilaId, premiere, "Objectifs trop vagues");
        declarer(EtapeStage.CAHIER_DES_CHARGES);

        assertThat(statuts()).containsExactly(
                StatutProgression.REFUSEE, StatutProgression.EN_ATTENTE_VALIDATION);
        assertThat(progressionService.listerProgressions(stageId).getFirst().getCommentaire())
                .isEqualTo("Objectifs trop vagues");
    }

    @Test
    void refuseLesAutresUtilisateurs() {
        UUID karimId = donnees.enseignant("P002", "Karim");
        UUID id = declarerAvecLivrable(EtapeStage.CAHIER_DES_CHARGES);

        assertThatThrownBy(() -> progressionService.valider(karimId, id, null))
                .isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> progressionService.declarer(UUID.randomUUID(),
                new NouvelleProgression(stageId, EtapeStage.CONCEPTION, "Diagrammes", 50)))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void refuseUnLienDangereuxOuUnPourcentageInvalide() {
        UUID id = declarer(EtapeStage.CAHIER_DES_CHARGES);

        assertThatThrownBy(() -> progressionService.deposerLivrable(etudiantId,
                new NouveauLivrable(id, "Rapport", TypeLivrable.RAPPORT, "javascript:alert(1)")))
                .isInstanceOf(ConstraintViolationException.class);
        assertThatThrownBy(() -> progressionService.declarer(etudiantId,
                new NouvelleProgression(stageId, EtapeStage.CONCEPTION, "Diagrammes", 101)))
                .isInstanceOf(ConstraintViolationException.class);
    }

    private UUID declarer(EtapeStage etape) {
        return progressionService.declarer(etudiantId,
                new NouvelleProgression(stageId, etape, "Travail réalisé", 100)).getId();
    }

    private UUID declarerAvecLivrable(EtapeStage etape) {
        UUID id = declarer(etape);
        progressionService.deposerLivrable(etudiantId, new NouveauLivrable(
                id, "Document", TypeLivrable.RAPPORT, "https://example.com/document"));
        return id;
    }

    private Iterable<StatutProgression> statuts() {
        return progressionService.listerProgressions(stageId).stream().map(Progression::getStatut).toList();
    }
}
