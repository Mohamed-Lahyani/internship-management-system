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
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class Observation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "suivi_id")
    private Suivi suivi;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeObservation type;

    @Column(nullable = false, length = 2000)
    private String contenu;

    @Column(nullable = false)
    private LocalDateTime dateCreation;

    protected Observation() {
    }

    public Observation(Suivi suivi, TypeObservation type, String contenu, LocalDateTime dateCreation) {
        if (suivi.getStatut() == StatutSuivi.ANNULE) {
            throw new RegleMetierException("Une réunion annulée ne peut pas recevoir d'observation.");
        }
        this.suivi = suivi;
        this.type = type;
        this.contenu = contenu;
        this.dateCreation = dateCreation;
    }

    public UUID getId() {
        return id;
    }

    public Suivi getSuivi() {
        return suivi;
    }

    public TypeObservation getType() {
        return type;
    }

    public String getContenu() {
        return contenu;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }
}
