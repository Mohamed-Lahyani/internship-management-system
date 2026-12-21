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
public class Progression {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id")
    private Stage stage;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EtapeStage etape;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private int pourcentage;

    @Column(nullable = false)
    private LocalDateTime dateDeclaration;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutProgression statut = StatutProgression.EN_ATTENTE_VALIDATION;

    @Column(length = 1000)
    private String commentaire;

    private LocalDateTime dateDecision;

    @Version
    private Long version;

    protected Progression() {
    }

    public Progression(Stage stage, EtapeStage etape, String description,
                       int pourcentage, LocalDateTime dateDeclaration) {
        this.stage = stage;
        this.etape = etape;
        this.description = description;
        this.pourcentage = pourcentage;
        this.dateDeclaration = dateDeclaration;
    }

    public void valider(String commentaire, LocalDateTime date) {
        decider(StatutProgression.VALIDEE, commentaire, date);
    }

    public void refuser(String motif, LocalDateTime date) {
        decider(StatutProgression.REFUSEE, motif, date);
    }

    public boolean estEnAttente() {
        return statut == StatutProgression.EN_ATTENTE_VALIDATION;
    }

    private void decider(StatutProgression decision, String commentaire, LocalDateTime date) {
        if (!estEnAttente()) {
            throw new RegleMetierException("Cette progression a déjà été validée ou refusée.");
        }
        this.statut = decision;
        this.commentaire = commentaire;
        this.dateDecision = date;
    }

    public UUID getId() {
        return id;
    }

    public Stage getStage() {
        return stage;
    }

    public EtapeStage getEtape() {
        return etape;
    }

    public String getDescription() {
        return description;
    }

    public int getPourcentage() {
        return pourcentage;
    }

    public LocalDateTime getDateDeclaration() {
        return dateDeclaration;
    }

    public StatutProgression getStatut() {
        return statut;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public LocalDateTime getDateDecision() {
        return dateDecision;
    }
}
