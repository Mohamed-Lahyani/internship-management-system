package com.iit.internship.controller.mvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.iit.internship.TestcontainersConfiguration;
import com.iit.internship.model.EtapeStage;
import com.iit.internship.service.DonneesDeTest;
import com.iit.internship.service.IEncadrementService;
import com.iit.internship.service.IProgressionService;
import com.iit.internship.service.IStageService;
import com.iit.internship.service.NouvelleProgression;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Leila a encore la page du stage ouverte alors que l'administrateur vient de le confier à Karim. */
@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, DonneesDeTest.class})
class StageReaffecteIntegrationTests {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private DonneesDeTest donnees;
    @Autowired
    private IEncadrementService encadrementService;
    @Autowired
    private IStageService stageService;
    @Autowired
    private IProgressionService progressionService;
    @Autowired
    private UserDetailsService comptes;

    private UUID stageId;
    private UUID progressionId;
    private UserDetails leila;

    @BeforeEach
    void preparer() {
        UUID leilaId = donnees.enseignant("P001", "Leila");
        UUID karimId = donnees.enseignant("P002", "Karim");
        stageId = donnees.stage();
        encadrementService.affecter(stageId, leilaId);
        stageService.demarrer(stageId);
        UUID etudiantId = stageService.trouver(stageId).getEtudiant().getId();
        progressionId = progressionService.declarer(etudiantId, new NouvelleProgression(
                stageId, EtapeStage.CAHIER_DES_CHARGES, "Besoins rédigés", 100)).getId();
        encadrementService.affecter(stageId, karimId);
        leila = comptes.loadUserByUsername("leila@iit.tn");
    }

    @AfterEach
    void vider() {
        donnees.vider();
    }

    @Test
    void uneActionDeLAncienEncadrantRameneALaListeAvecUnMessage() throws Exception {
        verifierRetourALaListe(post("/enseignant/stages/{s}/progressions/{p}/valider", stageId, progressionId)
                .param("commentaire", "Bon travail"));
        verifierRetourALaListe(post("/enseignant/stages/{s}/reunions", stageId)
                .param("dateHeure", "2030-01-15T10:00")
                .param("mode", "EN_LIGNE")
                .param("ordreDuJour", "Point d'avancement"));
    }

    private void verifierRetourALaListe(MockHttpServletRequestBuilder action) throws Exception {
        var flash = mockMvc.perform(action.with(user(leila)).with(csrf()))
                .andExpect(redirectedUrl("/enseignant/stages"))
                .andReturn().getFlashMap();

        mockMvc.perform(get("/enseignant/stages").with(user(leila)).flashAttrs(flash))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("encadrant actuel du stage")));
    }
}
