package com.iit.internship.model;

public enum StatutStage {
    PLANIFIE,
    EN_COURS,
    TERMINE,
    ANNULE;

    public boolean peutDevenir(StatutStage suivant) {
        return switch (this) {
            case PLANIFIE -> suivant == EN_COURS || suivant == ANNULE;
            case EN_COURS -> suivant == TERMINE || suivant == ANNULE;
            case TERMINE, ANNULE -> false;
        };
    }

    public boolean estFinal() {
        return this == TERMINE || this == ANNULE;
    }
}
