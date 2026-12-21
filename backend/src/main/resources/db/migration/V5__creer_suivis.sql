CREATE TABLE suivi (
    id             UUID          PRIMARY KEY,
    affectation_id UUID          NOT NULL REFERENCES affectation_encadrement (id),
    date_heure     TIMESTAMP     NOT NULL,
    mode           VARCHAR(20)   NOT NULL,
    ordre_du_jour  VARCHAR(500)  NOT NULL,
    compte_rendu   VARCHAR(4000),
    statut         VARCHAR(20)   NOT NULL,
    version        BIGINT        NOT NULL,
    CONSTRAINT ck_suivi_mode CHECK (mode IN ('PRESENTIEL', 'EN_LIGNE')),
    CONSTRAINT ck_suivi_statut CHECK (statut IN ('PLANIFIE', 'REALISE', 'ANNULE')),
    CONSTRAINT ck_suivi_compte_rendu
        CHECK ((statut = 'REALISE') = (compte_rendu IS NOT NULL))
);

CREATE INDEX ix_suivi_affectation ON suivi (affectation_id);

CREATE TABLE observation (
    id            UUID          PRIMARY KEY,
    suivi_id      UUID          NOT NULL REFERENCES suivi (id),
    type          VARCHAR(20)   NOT NULL,
    contenu       VARCHAR(2000) NOT NULL,
    date_creation TIMESTAMP     NOT NULL,
    CONSTRAINT ck_observation_type CHECK (type IN ('OBSERVATION', 'RECOMMANDATION'))
);

CREATE INDEX ix_observation_suivi ON observation (suivi_id);
