package com.iit.internship.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "type_utilisateur", length = 20)
public abstract class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 20)
    private String matricule;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(nullable = false, length = 100)
    private String motDePasseHash;

    @Column(nullable = false)
    private boolean actif = true;

    @ManyToMany
    @JoinTable(name = "utilisateur_role",
            joinColumns = @JoinColumn(name = "utilisateur_id"),
            inverseJoinColumns = @JoinColumn(name = "role_nom"))
    private Set<Role> roles = new HashSet<>();

    protected Utilisateur() {
    }

    protected Utilisateur(String matricule, String nom, String prenom,
                          String email, String motDePasseHash, Role role) {
        this.matricule = matricule;
        this.nom = nom;
        this.prenom = prenom;
        this.email = normaliserEmail(email);
        this.motDePasseHash = motDePasseHash;
        this.roles.add(role);
    }

    public static String normaliserEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public void modifierProfil(String nom, String prenom) {
        this.nom = nom;
        this.prenom = prenom;
    }

    public void desactiver() {
        this.actif = false;
    }

    public void reactiver() {
        this.actif = true;
    }

    public boolean aLeRole(String nomRole) {
        return roles.stream().anyMatch(role -> role.getNom().equals(nomRole));
    }

    public UUID getId() {
        return id;
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public String getEmail() {
        return email;
    }

    public String getMotDePasseHash() {
        return motDePasseHash;
    }

    public boolean isActif() {
        return actif;
    }

    public Set<Role> getRoles() {
        return Set.copyOf(roles);
    }
}
