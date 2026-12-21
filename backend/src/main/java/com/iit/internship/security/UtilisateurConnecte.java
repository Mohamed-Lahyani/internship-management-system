package com.iit.internship.security;

import com.iit.internship.model.Utilisateur;
import java.util.UUID;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

/** L'utilisateur connecté, tel que les contrôleurs le reçoivent avec @AuthenticationPrincipal. */
public class UtilisateurConnecte extends User {

    private final UUID id;
    private final String nomComplet;

    public UtilisateurConnecte(Utilisateur utilisateur) {
        super(utilisateur.getEmail(), utilisateur.getMotDePasseHash(), utilisateur.isActif(),
                true, true, true,
                utilisateur.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getNom()))
                        .toList());
        this.id = utilisateur.getId();
        this.nomComplet = utilisateur.getPrenom() + " " + utilisateur.getNom();
    }

    public UUID getId() {
        return id;
    }

    public String getNomComplet() {
        return nomComplet;
    }
}
