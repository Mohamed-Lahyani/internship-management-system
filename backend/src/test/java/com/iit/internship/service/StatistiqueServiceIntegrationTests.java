package com.iit.internship.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.model.EtapeStage;
import com.iit.internship.model.StatutStage;
import com.iit.internship.model.TypeLivrable;
import com.iit.internship.repository.Repartition;
import java.time.Clock;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import({TestcontainersConfiguration.class, DonneesDeTest.class})
class StatistiqueServiceIntegrationTests {

    @Autowired
    private IStatistiqueService statistiqueService;
    @Autowired
    private IStageService stageService;
    @Autowired
    private IEncadrementService encadrementService;
    @Autowired
    private IProgressionService progressionService;
    @Autowired
    private ICompteService compteService;
    @Autowired
    private DonneesDeTest donnees;
    @Autowired
    private Clock horloge;

    @AfterEach
    void vider() {
        donnees.vider();
    }

    @Test
    void renvoieDesZerosSansAucunStage() {
        Statistiques statistiques = statistiqueService.calculer();

        assertThat(statistiques.stagesParStatut()).hasSize(4).containsValue(0L);
        assertThat(statistiques.stagesParEntreprise()).isEmpty();
        assertThat(statistiques.stagesParEncadrant()).isEmpty();
        assertThat(statistiques.tauxEtapesValidees()).isZero();
    }

    @Test
    void compteLesStagesEtLesEtapesValidees() {
        UUID leilaId = donnees.enseignant("P001", "Leila");
        UUID premier = donnees.stage();
        UUID entrepriseId = stageService.trouver(premier).getEntreprise().getId();
        UUID deuxieme = stage("E002", entrepriseId);
        UUID annule = stage("E003", entrepriseId);
        encadrementService.affecter(premier, leilaId);
        encadrementService.affecter(deuxieme, leilaId);
        encadrementService.affecter(annule, leilaId);
        stageService.annuler(annule, "Désistement");
        stageService.demarrer(premier);
        validerLaPremiereEtape(premier, leilaId);

        Statistiques statistiques = statistiqueService.calculer();

        assertThat(statistiques.stagesParStatut())
                .containsEntry(StatutStage.PLANIFIE, 1L)
                .containsEntry(StatutStage.EN_COURS, 1L)
                .containsEntry(StatutStage.TERMINE, 0L)
                .containsEntry(StatutStage.ANNULE, 1L);
        assertThat(statistiques.stagesParEntreprise())
                .containsExactly(new Repartition("Sofrecom (Tunis)", 2));
        assertThat(statistiques.stagesParEncadrant())
                .containsExactly(new Repartition("Leila Trabelsi", 2));
        assertThat(statistiques.tauxEtapesValidees()).isEqualTo(10.0);
    }

    private UUID stage(String matricule, UUID entrepriseId) {
        UUID etudiantId = compteService.creerEtudiant(new NouvelEtudiant(matricule, "Gharbi", "Ines",
                matricule + "@iit.tn", "motdepasse", "3e année", "GLID")).getId();
        LocalDate debut = LocalDate.now(horloge);
        return stageService.creer(new NouveauStage("Site web", "Développement Angular",
                debut, debut.plusMonths(3), etudiantId, entrepriseId)).getId();
    }

    private void validerLaPremiereEtape(UUID stageId, UUID enseignantId) {
        UUID etudiantId = stageService.trouver(stageId).getEtudiant().getId();
        UUID id = progressionService.declarer(etudiantId, new NouvelleProgression(
                stageId, EtapeStage.CAHIER_DES_CHARGES, "Besoins rédigés", 100)).getId();
        progressionService.deposerLivrable(etudiantId, new NouveauLivrable(
                id, "Cahier des charges", TypeLivrable.RAPPORT, "https://example.com/cahier"));
        progressionService.valider(enseignantId, id, null);
    }
}
