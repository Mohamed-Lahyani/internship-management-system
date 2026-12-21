package com.iit.internship.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.util.UUID;

@Entity
public class Entreprise {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String raisonSociale;

    @Column(nullable = false, length = 60)
    private String ville;

    @Column(nullable = false, length = 80)
    private String secteurActivite;

    @Column(nullable = false, length = 200)
    private String adresse;

    @Column(nullable = false, length = 120)
    private String email;

    @Column(nullable = false, length = 20)
    private String telephone;

    @Column(nullable = false)
    private boolean actif = true;

    protected Entreprise() {
    }

    public Entreprise(String raisonSociale, String ville, String secteurActivite,
                      String adresse, String email, String telephone) {
        this.raisonSociale = raisonSociale.trim();
        this.ville = ville.trim();
        this.secteurActivite = secteurActivite;
        this.adresse = adresse;
        this.email = email;
        this.telephone = telephone;
    }

    public void modifierCoordonnees(String adresse, String email, String telephone) {
        this.adresse = adresse;
        this.email = email;
        this.telephone = telephone;
    }

    public void desactiver() {
        this.actif = false;
    }

    public void reactiver() {
        this.actif = true;
    }

    public UUID getId() {
        return id;
    }

    public String getRaisonSociale() {
        return raisonSociale;
    }

    public String getVille() {
        return ville;
    }

    public String getSecteurActivite() {
        return secteurActivite;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getEmail() {
        return email;
    }

    public String getTelephone() {
        return telephone;
    }

    public boolean isActif() {
        return actif;
    }
}
