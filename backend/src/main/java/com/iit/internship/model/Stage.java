package com.iit.internship.model;

import com.iit.internship.exception.RegleMetierException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;
import java.time.LocalDate;
import java.util.UUID;

@Entity
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String sujet;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutStage statut = StatutStage.PLANIFIE;

    @Column(length = 300)
    private String motifAnnulation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id")
    private Etudiant etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "entreprise_id")
    private Entreprise entreprise;

    @Version
    private Long version;

    protected Stage() {
    }

    public Stage(String sujet, String description, LocalDate dateDebut, LocalDate dateFin,
                 Etudiant etudiant, Entreprise entreprise) {
        if (!dateFin.isAfter(dateDebut)) {
            throw new RegleMetierException("La date de fin doit être après la date de début.");
        }
        this.sujet = sujet;
        this.description = description;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.etudiant = etudiant;
        this.entreprise = entreprise;
    }

    public void demarrer(LocalDate aujourdHui) {
        if (aujourdHui.isBefore(dateDebut)) {
            throw new RegleMetierException("Le stage ne peut pas démarrer avant sa date de début.");
        }
        changerStatut(StatutStage.EN_COURS);
    }

    public void terminer() {
        changerStatut(StatutStage.TERMINE);
    }

    public void annuler(String motif) {
        changerStatut(StatutStage.ANNULE);
        this.motifAnnulation = motif;
    }

    public boolean estModifiable() {
        return !statut.estFinal();
    }

    private void changerStatut(StatutStage suivant) {
        if (!statut.peutDevenir(suivant)) {
            throw new RegleMetierException(
                    "Un stage " + statut + " ne peut pas passer à " + suivant + ".");
        }
        this.statut = suivant;
    }

    public UUID getId() {
        return id;
    }

    public String getSujet() {
        return sujet;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public StatutStage getStatut() {
        return statut;
    }

    public String getMotifAnnulation() {
        return motifAnnulation;
    }

    public Etudiant getEtudiant() {
        return etudiant;
    }

    public Entreprise getEntreprise() {
        return entreprise;
    }
}
