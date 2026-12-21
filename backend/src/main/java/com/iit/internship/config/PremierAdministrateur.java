package com.iit.internship.config;

import com.iit.internship.model.Role;
import com.iit.internship.repository.UtilisateurRepository;
import com.iit.internship.service.ICompteService;
import com.iit.internship.service.NouvelAdministrateur;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Crée un administrateur au démarrage si la base n'en contient aucun. */
@Component
public class PremierAdministrateur implements ApplicationRunner {

    private final ICompteService compteService;
    private final UtilisateurRepository utilisateurRepository;
    private final String email;
    private final String motDePasse;

    public PremierAdministrateur(ICompteService compteService,
                                 UtilisateurRepository utilisateurRepository,
                                 @Value("${app.admin.email}") String email,
                                 @Value("${app.admin.mot-de-passe}") String motDePasse) {
        this.compteService = compteService;
        this.utilisateurRepository = utilisateurRepository;
        this.email = email;
        this.motDePasse = motDePasse;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (email.isBlank() || utilisateurRepository.existsByRolesNom(Role.ADMIN)) {
            return;
        }
        compteService.creerAdministrateur(
                new NouvelAdministrateur("ADMIN", "Administrateur", "Premier", email, motDePasse));
    }
}
