package com.iit.internship.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ETUDIANT")
public class Etudiant extends Utilisateur {

    @Column(nullable = false, length = 30)
    private String niveau;

    @Column(nullable = false, length = 80)
    private String specialite;

    protected Etudiant() {
    }

    public Etudiant(String matricule, String nom, String prenom, String email,
                    String motDePasseHash, Role role, String niveau, String specialite) {
        super(matricule, nom, prenom, email, motDePasseHash, role);
        this.niveau = niveau;
        this.specialite = specialite;
    }

    public String getNiveau() {
        return niveau;
    }

    public String getSpecialite() {
        return specialite;
    }
}
