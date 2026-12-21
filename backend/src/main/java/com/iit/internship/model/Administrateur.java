package com.iit.internship.model;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMINISTRATEUR")
public class Administrateur extends Utilisateur {

    protected Administrateur() {
    }

    public Administrateur(String matricule, String nom, String prenom, String email,
                          String motDePasseHash, Role role) {
        super(matricule, nom, prenom, email, motDePasseHash, role);
    }
}
