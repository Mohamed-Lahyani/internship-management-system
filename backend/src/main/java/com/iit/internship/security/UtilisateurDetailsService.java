package com.iit.internship.security;

import com.iit.internship.model.Utilisateur;
import com.iit.internship.repository.UtilisateurRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Adapte nos comptes à Spring Security. */
@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) {
        return utilisateurRepository.findByEmail(Utilisateur.normaliserEmail(email))
                .map(UtilisateurConnecte::new)
                .orElseThrow(() -> new UsernameNotFoundException("Compte introuvable."));
    }
}
