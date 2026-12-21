package com.iit.internship.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.model.Enseignant;
import com.iit.internship.model.Etudiant;
import com.iit.internship.model.Role;
import com.iit.internship.model.Utilisateur;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

@DataJpaTest
@Import(TestcontainersConfiguration.class)
class UtilisateurRepositoryTests {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TestEntityManager entityManager;

    @Test
    void enregistreEtRelitUnEtudiantAvecSonRole() {
        utilisateurRepository.saveAndFlush(etudiant("E001", "Sami@IIT.tn"));
        entityManager.clear();

        Utilisateur relu = utilisateurRepository.findByEmail("sami@iit.tn").orElseThrow();

        assertThat(relu).isInstanceOf(Etudiant.class);
        assertThat(((Etudiant) relu).getNiveau()).isEqualTo("3e année");
        assertThat(relu.isActif()).isTrue();
        assertThat(relu.aLeRole(Role.ETUDIANT)).isTrue();
    }

    @Test
    void refuseDeuxComptesAvecLeMemeEmail() {
        utilisateurRepository.saveAndFlush(etudiant("E001", "sami@iit.tn"));

        assertThatThrownBy(() -> utilisateurRepository.saveAndFlush(enseignant("P001", "SAMI@iit.tn")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_utilisateur_email");
    }

    @Test
    void refuseDeuxComptesAvecLeMemeMatricule() {
        utilisateurRepository.saveAndFlush(etudiant("X001", "sami@iit.tn"));

        assertThatThrownBy(() -> utilisateurRepository.saveAndFlush(enseignant("X001", "leila@iit.tn")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("uk_utilisateur_matricule");
    }

    private Etudiant etudiant(String matricule, String email) {
        Role role = roleRepository.findById(Role.ETUDIANT).orElseThrow();
        return new Etudiant(matricule, "Ben Ali", "Sami", email, "hash", role, "3e année", "GLID");
    }

    private Enseignant enseignant(String matricule, String email) {
        Role role = roleRepository.findById(Role.ENSEIGNANT).orElseThrow();
        return new Enseignant(matricule, "Trabelsi", "Leila", email, "hash", role, "Maître assistant");
    }
}
