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
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class Suivi {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "affectation_id")
    private AffectationEncadrement affectation;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModeSuivi mode;

    @Column(nullable = false, length = 500)
    private String ordreDuJour;

    @Column(length = 4000)
    private String compteRendu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutSuivi statut = StatutSuivi.PLANIFIE;

    @Version
    private Long version;

    protected Suivi() {
    }

    public Suivi(AffectationEncadrement affectation, LocalDateTime dateHeure,
                 ModeSuivi mode, String ordreDuJour) {
        this.affectation = affectation;
        this.dateHeure = dateHeure;
        this.mode = mode;
        this.ordreDuJour = ordreDuJour;
    }

    public void realiser(String compteRendu, LocalDateTime maintenant) {
        verifierPlanifie();
        if (maintenant.isBefore(dateHeure)) {
            throw new RegleMetierException("Le compte rendu ne peut pas être saisi avant la réunion.");
        }
        this.compteRendu = compteRendu;
        this.statut = StatutSuivi.REALISE;
    }

    public void annuler() {
        verifierPlanifie();
        this.statut = StatutSuivi.ANNULE;
    }

    private void verifierPlanifie() {
        if (statut != StatutSuivi.PLANIFIE) {
            throw new RegleMetierException("Cette réunion est déjà réalisée ou annulée.");
        }
    }

    public UUID getId() {
        return id;
    }

    public AffectationEncadrement getAffectation() {
        return affectation;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public ModeSuivi getMode() {
        return mode;
    }

    public String getOrdreDuJour() {
        return ordreDuJour;
    }

    public String getCompteRendu() {
        return compteRendu;
    }

    public StatutSuivi getStatut() {
        return statut;
    }
}
