package com.iit.internship.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Role {

    public static final String ADMIN = "ADMIN";
    public static final String ENSEIGNANT = "ENSEIGNANT";
    public static final String ETUDIANT = "ETUDIANT";

    @Id
    @Column(length = 30)
    private String nom;

    @Column(nullable = false, length = 150)
    private String description;

    protected Role() {
    }

    public String getNom() {
        return nom;
    }

    public String getDescription() {
        return description;
    }
}
