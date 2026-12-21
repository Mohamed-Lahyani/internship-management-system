package com.iit.internship.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.model.Etudiant;
import com.iit.internship.model.Role;
import com.iit.internship.model.Utilisateur;
import com.iit.internship.repository.UtilisateurRepository;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class CompteServiceIntegrationTests {

    @Autowired
    private ICompteService compteService;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @AfterEach
    void viderLesComptes() {
        utilisateurRepository.deleteAll();
    }

    @Test
    void creeUnEtudiantAvecSonRoleEtUnMotDePasseHache() {
        Etudiant etudiant = compteService.creerEtudiant(demande("motdepasse"));

        assertThat(etudiant.getId()).isNotNull();
        assertThat(etudiant.getEmail()).isEqualTo("sami@iit.tn");
        assertThat(etudiant.aLeRole(Role.ETUDIANT)).isTrue();
        assertThat(etudiant.getMotDePasseHash()).isNotEqualTo("motdepasse");
        assertThat(passwordEncoder.matches("motdepasse", etudiant.getMotDePasseHash())).isTrue();
        assertThat(compteService.listerEtudiants()).hasSize(1);
        assertThat(compteService.listerEnseignants()).isEmpty();
    }

    @Test
    void refuseUnMotDePasseTropCourtSansRienEnregistrer() {
        assertThatThrownBy(() -> compteService.creerEtudiant(demande("court")))
                .isInstanceOf(ConstraintViolationException.class);
        assertThat(utilisateurRepository.count()).isZero();
    }

    @Test
    void enregistreLaDesactivationEtLaReactivation() {
        Etudiant etudiant = compteService.creerEtudiant(demande("motdepasse"));

        compteService.desactiver(etudiant.getId());
        assertThat(relire(etudiant).isActif()).isFalse();

        compteService.reactiver(etudiant.getId());
        assertThat(relire(etudiant).isActif()).isTrue();
    }

    private Utilisateur relire(Etudiant etudiant) {
        return utilisateurRepository.findById(etudiant.getId()).orElseThrow();
    }

    private NouvelEtudiant demande(String motDePasse) {
        return new NouvelEtudiant("E001", "Ben Ali", "Sami", "Sami@IIT.tn", motDePasse, "3e année", "GLID");
    }
}
