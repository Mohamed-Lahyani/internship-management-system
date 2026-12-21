CREATE TABLE progression (
    id               UUID          PRIMARY KEY,
    stage_id         UUID          NOT NULL REFERENCES stage (id),
    etape            VARCHAR(30)   NOT NULL,
    description      VARCHAR(2000) NOT NULL,
    pourcentage      INTEGER       NOT NULL,
    date_declaration TIMESTAMP     NOT NULL,
    statut           VARCHAR(30)   NOT NULL,
    commentaire      VARCHAR(1000),
    date_decision    TIMESTAMP,
    version          BIGINT        NOT NULL,
    CONSTRAINT ck_progression_etape CHECK (etape IN
        ('CAHIER_DES_CHARGES', 'CONCEPTION', 'REALISATION', 'TESTS', 'RAPPORT')),
    CONSTRAINT ck_progression_pourcentage CHECK (pourcentage BETWEEN 0 AND 100),
    CONSTRAINT ck_progression_statut CHECK (statut IN
        ('EN_ATTENTE_VALIDATION', 'VALIDEE', 'REFUSEE')),
    CONSTRAINT ck_progression_decision
        CHECK ((statut = 'EN_ATTENTE_VALIDATION') = (date_decision IS NULL))
);

-- Une seule progression en attente ou validée par étape ; les refus restent en historique
CREATE UNIQUE INDEX uk_progression_active_par_etape
    ON progression (stage_id, etape)
    WHERE statut IN ('EN_ATTENTE_VALIDATION', 'VALIDEE');

CREATE TABLE livrable (
    id             UUID         PRIMARY KEY,
    progression_id UUID         NOT NULL REFERENCES progression (id),
    nom            VARCHAR(100) NOT NULL,
    type           VARCHAR(20)  NOT NULL,
    url            VARCHAR(500) NOT NULL,
    date_depot     TIMESTAMP    NOT NULL,
    CONSTRAINT ck_livrable_type CHECK (type IN
        ('RAPPORT', 'CODE_SOURCE', 'PRESENTATION', 'AUTRE'))
);

CREATE INDEX ix_livrable_progression ON livrable (progression_id);
