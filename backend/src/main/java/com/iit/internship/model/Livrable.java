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
public class Livrable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "progression_id")
    private Progression progression;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeLivrable type;

    @Column(nullable = false, length = 500)
    private String url;

    @Column(nullable = false)
    private LocalDateTime dateDepot;

    protected Livrable() {
    }

    public Livrable(Progression progression, String nom, TypeLivrable type,
                    String url, LocalDateTime dateDepot) {
        if (!progression.estEnAttente()) {
            throw new RegleMetierException("Un livrable s'ajoute seulement à une progression en attente.");
        }
        this.progression = progression;
        this.nom = nom;
        this.type = type;
        this.url = url;
        this.dateDepot = dateDepot;
    }

    public UUID getId() {
        return id;
    }

    public Progression getProgression() {
        return progression;
    }

    public String getNom() {
        return nom;
    }

    public TypeLivrable getType() {
        return type;
    }

    public String getUrl() {
        return url;
    }

    public LocalDateTime getDateDepot() {
        return dateDepot;
    }
}
