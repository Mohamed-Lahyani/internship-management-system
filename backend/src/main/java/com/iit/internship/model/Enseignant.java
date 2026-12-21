package com.iit.internship.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ENSEIGNANT")
public class Enseignant extends Utilisateur {

    @Column(nullable = false, length = 50)
    private String grade;

    protected Enseignant() {
    }

    public Enseignant(String matricule, String nom, String prenom, String email,
                      String motDePasseHash, Role role, String grade) {
        super(matricule, nom, prenom, email, motDePasseHash, role);
        this.grade = grade;
    }

    public String getGrade() {
        return grade;
    }
}
