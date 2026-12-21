package com.iit.internship.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.model.Entreprise;
import com.iit.internship.repository.EntrepriseRepository;
import jakarta.validation.ConstraintViolationException;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class EntrepriseServiceIntegrationTests {

    @Autowired
    private IEntrepriseService entrepriseService;
    @Autowired
    private EntrepriseRepository entrepriseRepository;

    @AfterEach
    void viderLesEntreprises() {
        entrepriseRepository.deleteAll();
    }

    @Test
    void refuseLaMemeEntrepriseDansLaMemeVille() {
        entrepriseService.creer(demande("Sofrecom", "Tunis"));

        assertThatThrownBy(() -> entrepriseService.creer(demande("SOFRECOM", " tunis ")))
                .isInstanceOf(RegleMetierException.class);
        assertThat(entrepriseService.lister()).hasSize(1);
    }

    @Test
    void accepteLaMemeEntrepriseDansUneAutreVille() {
        entrepriseService.creer(demande("Sofrecom", "Tunis"));
        entrepriseService.creer(demande("Sofrecom", "Sfax"));

        assertThat(entrepriseService.lister()).extracting(Entreprise::getVille)
                .containsExactly("Sfax", "Tunis");
    }

    @Test
    void laBaseRefuseUnDoublonMemeSansPasserParLeService() {
        entrepriseRepository.saveAndFlush(entreprise("Sofrecom", "Tunis"));

        assertThatThrownBy(() -> entrepriseRepository.saveAndFlush(entreprise("sofrecom", "TUNIS")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_entreprise_nom_ville");
    }

    @Test
    void modifieLesCoordonneesEtDesactive() {
        UUID id = entrepriseService.creer(demande("Sofrecom", "Tunis")).getId();

        entrepriseService.modifierCoordonnees(id,
                new CoordonneesEntreprise("Rue du Lac", "stages@sofrecom.tn", "71000001"));
        entrepriseService.desactiver(id);

        Entreprise relue = entrepriseService.trouver(id);
        assertThat(relue.getAdresse()).isEqualTo("Rue du Lac");
        assertThat(relue.getEmail()).isEqualTo("stages@sofrecom.tn");
        assertThat(relue.isActif()).isFalse();
    }

    @Test
    void refuseUnEmailInvalide() {
        NouvelleEntreprise invalide = new NouvelleEntreprise(
                "Sofrecom", "Tunis", "Informatique", "Centre-ville", "pas-un-email", "71000000");

        assertThatThrownBy(() -> entrepriseService.creer(invalide))
                .isInstanceOf(ConstraintViolationException.class);
    }

    @Test
    void signaleUneEntrepriseIntrouvable() {
        assertThatThrownBy(() -> entrepriseService.trouver(UUID.randomUUID()))
                .isInstanceOf(RessourceIntrouvableException.class);
    }

    private NouvelleEntreprise demande(String nom, String ville) {
        return new NouvelleEntreprise(nom, ville, "Informatique", "Centre-ville", "contact@sofrecom.tn", "71000000");
    }

    private Entreprise entreprise(String nom, String ville) {
        return new Entreprise(nom, ville, "Informatique", "Centre-ville", "contact@sofrecom.tn", "71000000");
    }
}
