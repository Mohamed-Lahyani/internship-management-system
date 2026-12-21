package com.iit.internship.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.iit.internship.exception.RegleMetierException;
import com.iit.internship.exception.RessourceIntrouvableException;
import com.iit.internship.repository.EnseignantRepository;
import com.iit.internship.repository.EtudiantRepository;
import com.iit.internship.repository.RoleRepository;
import com.iit.internship.repository.UtilisateurRepository;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class CompteServiceImplTests {

    @Mock
    private UtilisateurRepository utilisateurRepository;
    @Mock
    private EtudiantRepository etudiantRepository;
    @Mock
    private EnseignantRepository enseignantRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private CompteServiceImpl compteService;

    @Test
    void refuseUnEmailDejaUtiliseSansRienEnregistrer() {
        when(utilisateurRepository.existsByEmail("sami@iit.tn")).thenReturn(true);
        NouvelEtudiant demande = new NouvelEtudiant(
                "E001", "Ben Ali", "Sami", "SAMI@iit.tn", "motdepasse", "3e année", "GLID");

        assertThatThrownBy(() -> compteService.creerEtudiant(demande))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("email");
        verify(etudiantRepository, never()).save(any());
    }

    @Test
    void refuseUnMatriculeDejaUtiliseSansRienEnregistrer() {
        when(utilisateurRepository.existsByMatricule("P001")).thenReturn(true);
        NouvelEnseignant demande = new NouvelEnseignant(
                "P001", "Trabelsi", "Leila", "leila@iit.tn", "motdepasse", "Maître assistant");

        assertThatThrownBy(() -> compteService.creerEnseignant(demande))
                .isInstanceOf(RegleMetierException.class)
                .hasMessageContaining("matricule");
        verify(enseignantRepository, never()).save(any());
    }

    @Test
    void signaleUnCompteIntrouvable() {
        UUID id = UUID.randomUUID();
        when(utilisateurRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> compteService.desactiver(id))
                .isInstanceOf(RessourceIntrouvableException.class);
    }
}
