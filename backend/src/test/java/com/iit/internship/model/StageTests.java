package com.iit.internship.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iit.internship.exception.RegleMetierException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class StageTests {

    private static final LocalDate DEBUT = LocalDate.of(2027, 2, 1);
    private static final LocalDate FIN = LocalDate.of(2027, 6, 30);

    @Test
    void suitLeCycleNormal() {
        Stage stage = stage();
        assertThat(stage.getStatut()).isEqualTo(StatutStage.PLANIFIE);

        stage.demarrer(DEBUT);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.EN_COURS);

        stage.terminer();
        assertThat(stage.getStatut()).isEqualTo(StatutStage.TERMINE);
        assertThat(stage.estModifiable()).isFalse();
    }

    @Test
    void refuseUneDateDeFinQuiNestPasApresLeDebut() {
        assertThatThrownBy(() -> new Stage("Sujet", "Description", DEBUT, DEBUT, null, null))
                .isInstanceOf(RegleMetierException.class);
    }

    @Test
    void refuseDeDemarrerAvantLaDateDeDebut() {
        Stage stage = stage();

        assertThatThrownBy(() -> stage.demarrer(DEBUT.minusDays(1)))
                .isInstanceOf(RegleMetierException.class);
        assertThat(stage.getStatut()).isEqualTo(StatutStage.PLANIFIE);
    }

    @Test
    void refuseDeTerminerUnStageNonDemarre() {
        assertThatThrownBy(() -> stage().terminer()).isInstanceOf(RegleMetierException.class);
    }

    @Test
    void refuseDeModifierUnStageAnnule() {
        Stage stage = stage();
        stage.annuler("Désistement");

        assertThat(stage.getMotifAnnulation()).isEqualTo("Désistement");
        assertThatThrownBy(() -> stage.demarrer(DEBUT)).isInstanceOf(RegleMetierException.class);
        assertThatThrownBy(() -> stage.annuler("Autre motif")).isInstanceOf(RegleMetierException.class);
        assertThat(stage.getMotifAnnulation()).isEqualTo("Désistement");
    }

    private Stage stage() {
        return new Stage("Sujet", "Description", DEBUT, FIN, null, null);
    }
}
