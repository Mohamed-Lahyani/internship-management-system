package com.iit.internship.model;

import java.util.Optional;

/** Les étapes d'un stage, dans l'ordre où elles doivent être validées. */
public enum EtapeStage {
    CAHIER_DES_CHARGES,
    CONCEPTION,
    REALISATION,
    TESTS,
    RAPPORT;

    public Optional<EtapeStage> precedente() {
        return ordinal() == 0 ? Optional.empty() : Optional.of(values()[ordinal() - 1]);
    }
}
