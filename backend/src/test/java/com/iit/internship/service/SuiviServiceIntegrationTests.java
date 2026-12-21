package com.iit.internship.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.exception.AccesRefuseException;
import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.model.ModeSuivi;
import com.iit.internship.model.StatutSuivi;
import com.iit.internship.model.Suivi;
import com.iit.internship.model.TypeObservation;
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
class SuiviServiceIntegrationTests {

    @Autowired
    private ISuiviService suiviService;
    @Autowired
    private IEncadrementService encadrementService;
    @Autowired
    private IStageService stageService;
    @Autowired
    private DonneesDeTest donnees;
    @Autowired
    private Clock horloge;

    private UUID stageId;
    private UUID leilaId;
    private UUID karimId;

    @BeforeEach
    void preparer() {
        leilaId = donnees.enseignant("P001", "Leila");
        karimId = donnees.enseignant("P002", "Karim");
        stageId = donnees.stage();
        encadrementService.affecter(stageId, leilaId);
    }

    @AfterEach
    void vider() {
        donnees.vider();
    }

    @Test
    void enregistreUneReunionEtSonCompteRendu() {
        UUID suiviId = planifier(hier());

        suiviService.realiser(leilaId, suiviId, "Le cahier des charges est validé.");

        Suivi suivi = suiviService.listerSuivis(stageId).getFirst();
        assertThat(suivi.getStatut()).isEqualTo(StatutSuivi.REALISE);
        assertThat(suivi.getCompteRendu()).isEqualTo("Le cahier des charges est validé.");
        assertThat(suivi.getAffectation().getEnseignant().getPrenom()).isEqualTo("Leila");
    }

    @Test
    void ajouteUneRecommandation() {
        UUID suiviId = planifier(hier());

        suiviService.ajouterObservation(leilaId, recommandation(suiviId));

        assertThat(suiviService.listerObservations(stageId)).singleElement().satisfies(observation -> {
            assertThat(observation.getType()).isEqualTo(TypeObservation.RECOMMANDATION);
            assertThat(observation.getContenu()).isEqualTo("Ajouter des tests.");
        });
    }

    @Test
    void refuseUnEnseignantQuiNEncadrePasLeStage() {
        UUID suiviId = planifier(hier());

        assertThatThrownBy(() -> suiviService.planifier(karimId, demande(hier())))
                .isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> suiviService.realiser(karimId, suiviId, "Compte rendu"))
                .isInstanceOf(AccesRefuseException.class);
        assertThatThrownBy(() -> suiviService.ajouterObservation(karimId, recommandation(suiviId)))
                .isInstanceOf(AccesRefuseException.class);
    }

    @Test
    void refuseUnCompteRenduAvantLaReunion() {
        UUID suiviId = planifier(demain());

        assertThatThrownBy(() -> suiviService.realiser(leilaId, suiviId, "Compte rendu"))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void refuseUneObservationSurUneReunionAnnulee() {
        UUID suiviId = planifier(demain());
        suiviService.annuler(leilaId, suiviId);

        assertThatThrownBy(() -> suiviService.ajouterObservation(leilaId, recommandation(suiviId)))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void annulerLeStageAnnuleSeulementLesReunionsPlanifiees() {
        UUID tenue = planifier(hier());
        suiviService.realiser(leilaId, tenue, "Compte rendu");
        planifier(demain());

        stageService.annuler(stageId, "Désistement");

        assertThat(suiviService.listerSuivis(stageId)).extracting(Suivi::getStatut)
                .containsExactly(StatutSuivi.REALISE, StatutSuivi.ANNULE);
        assertThatThrownBy(() -> planifier(demain())).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void reaffecterAnnuleLesReunionsPlanifieesDeLAncienEncadrant() {
        UUID ancienne = planifier(demain());

        encadrementService.affecter(stageId, karimId);

        assertThat(suiviService.listerSuivis(stageId)).extracting(Suivi::getStatut)
                .containsExactly(StatutSuivi.ANNULE);
        assertThatThrownBy(() -> suiviService.annuler(leilaId, ancienne))
                .isInstanceOf(AccesRefuseException.class);
    }

    private UUID planifier(LocalDateTime dateHeure) {
        return suiviService.planifier(leilaId, demande(dateHeure)).getId();
    }

    private NouveauSuivi demande(LocalDateTime dateHeure) {
        return new NouveauSuivi(stageId, dateHeure, ModeSuivi.EN_LIGNE, "Avancement");
    }

    private NouvelleObservation recommandation(UUID suiviId) {
        return new NouvelleObservation(suiviId, TypeObservation.RECOMMANDATION, "Ajouter des tests.");
    }

    private LocalDateTime hier() {
        return LocalDateTime.now(horloge).minusDays(1);
    }

    private LocalDateTime demain() {
        return LocalDateTime.now(horloge).plusDays(1);
    }
}
