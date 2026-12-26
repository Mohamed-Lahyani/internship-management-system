package com.iit.internship.dto;

import com.iit.internship.model.*;
import java.util.UUID;

public record UtilisateurDto(UUID id, String matricule, String nom, String prenom, String email,
                             boolean actif, String detail) {
    public static UtilisateurDto de(Etudiant e) {
        return creer(e, e.getNiveau() + " - " + e.getSpecialite());
    }
    public static UtilisateurDto de(Enseignant e) {
        return creer(e, e.getGrade());
    }
    private static UtilisateurDto creer(Utilisateur u, String detail) {
        return new UtilisateurDto(u.getId(), u.getMatricule(), u.getNom(), u.getPrenom(),
                u.getEmail(), u.isActif(), detail);
    }
}
