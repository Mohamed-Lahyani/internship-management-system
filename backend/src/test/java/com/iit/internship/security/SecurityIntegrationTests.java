package com.iit.internship.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.config.PremierAdministrateur;
import com.iit.internship.model.Role;
import com.iit.internship.repository.UtilisateurRepository;
import com.iit.internship.service.ICompteService;
import com.iit.internship.service.NouvelEtudiant;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** Aucune page n'existe encore : un accès autorisé répond donc 404, un accès refusé 403. */
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class SecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ICompteService compteService;
    @Autowired
    private UtilisateurRepository utilisateurRepository;

    private UUID etudiantId;

    @BeforeEach
    void preparer() {
        etudiantId = compteService.creerEtudiant(new NouvelEtudiant(
                "E001", "Ben Ali", "Sami", "sami@iit.tn", "motdepasse", "3e année", "GLID")).getId();
    }

    @AfterEach
    void vider() {
        utilisateurRepository.deleteAll();
    }

    @Test
    void unVisiteurEstRedirigeSurLeWebEtRecoit401SurLApi() throws Exception {
        mockMvc.perform(get("/admin/stages")).andExpect(redirectedUrl("/login"));
        mockMvc.perform(get("/api/admin/stages")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }

    @Test
    void connecteUnEtudiantAvecSonIdentifiantEtSonRole() throws Exception {
        mockMvc.perform(formLogin().user("Sami@IIT.tn").password("motdepasse"))
                .andExpect(authenticated().withRoles("ETUDIANT")
                        .withAuthentication(authentification -> assertThat(
                                ((UtilisateurConnecte) authentification.getPrincipal()).getId())
                                .isEqualTo(etudiantId)));
    }

    @Test
    void refuseUnMauvaisMotDePasseEtUnCompteDesactive() throws Exception {
        mockMvc.perform(formLogin().user("sami@iit.tn").password("mauvais")).andExpect(unauthenticated());

        compteService.desactiver(etudiantId);
        mockMvc.perform(formLogin().user("sami@iit.tn").password("motdepasse")).andExpect(unauthenticated());
    }

    @Test
    void chaqueRoleAccedeSeulementASonEspace() throws Exception {
        for (String prefixe : new String[] {"", "/api"}) {
            mockMvc.perform(get(prefixe + "/etudiant/stage").with(user("e").roles("ETUDIANT")))
                    .andExpect(status().isNotFound());
            mockMvc.perform(get(prefixe + "/admin/stages").with(user("e").roles("ETUDIANT")))
                    .andExpect(status().isForbidden());
            mockMvc.perform(get(prefixe + "/enseignant/stages").with(user("e").roles("ETUDIANT")))
                    .andExpect(status().isForbidden());
            mockMvc.perform(get(prefixe + "/admin/stages").with(user("a").roles("ADMIN")))
                    .andExpect(prefixe.isEmpty() ? status().isOk() : status().isNotFound());
        }
    }

    @Test
    void laConnexionDeLApiRepondParDesCodesHttp() throws Exception {
        mockMvc.perform(post("/api/login").with(csrf())
                        .param("username", "sami@iit.tn").param("password", "motdepasse"))
                .andExpect(status().isNoContent()).andExpect(authenticated());
        mockMvc.perform(post("/api/login").with(csrf())
                        .param("username", "sami@iit.tn").param("password", "mauvais"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/login")
                        .param("username", "sami@iit.tn").param("password", "motdepasse"))
                .andExpect(status().isForbidden());
    }

    @Test
    void creeLePremierAdministrateurUneSeuleFois() {
        PremierAdministrateur initialisation = new PremierAdministrateur(
                compteService, utilisateurRepository, "admin@iit.tn", "motdepasse");

        initialisation.run(null);
        initialisation.run(null);

        assertThat(utilisateurRepository.existsByRolesNom(Role.ADMIN)).isTrue();
        assertThat(utilisateurRepository.count()).isEqualTo(2);
    }
}
