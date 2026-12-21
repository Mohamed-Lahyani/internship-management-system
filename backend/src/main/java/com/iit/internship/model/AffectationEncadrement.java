package com.iit.internship.model;

import com.iit.internship.exception.RegleMetierException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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
public class AffectationEncadrement {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id")
    private Stage stage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "enseignant_id")
    private Enseignant enseignant;

    @Column(nullable = false)
    private LocalDate dateAffectation;

    private LocalDate dateFin;

    @Version
    private Long version;

    protected AffectationEncadrement() {
    }

    public AffectationEncadrement(Stage stage, Enseignant enseignant, LocalDate dateAffectation) {
        this.stage = stage;
        this.enseignant = enseignant;
        this.dateAffectation = dateAffectation;
    }

    public void cloturer(LocalDate date) {
        if (!estActive()) {
            throw new RegleMetierException("Cette affectation est déjà clôturée.");
        }
        this.dateFin = date;
    }

    public boolean estActive() {
        return dateFin == null;
    }

    public UUID getId() {
        return id;
    }

    public Stage getStage() {
        return stage;
    }

    public Enseignant getEnseignant() {
        return enseignant;
    }

    public LocalDate getDateAffectation() {
        return dateAffectation;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }
}
