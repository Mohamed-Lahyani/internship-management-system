CREATE TABLE stage (
    id               UUID          PRIMARY KEY,
    sujet            VARCHAR(150)  NOT NULL,
    description      VARCHAR(2000) NOT NULL,
    date_debut       DATE          NOT NULL,
    date_fin         DATE          NOT NULL,
    statut           VARCHAR(20)   NOT NULL,
    motif_annulation VARCHAR(300),
    etudiant_id      UUID          NOT NULL REFERENCES etudiant (id),
    entreprise_id    UUID          NOT NULL REFERENCES entreprise (id),
    version          BIGINT        NOT NULL,
    CONSTRAINT ck_stage_dates CHECK (date_fin > date_debut),
    CONSTRAINT ck_stage_statut
        CHECK (statut IN ('PLANIFIE', 'EN_COURS', 'TERMINE', 'ANNULE')),
    CONSTRAINT ck_stage_motif
        CHECK ((statut = 'ANNULE') = (motif_annulation IS NOT NULL))
);

-- RG02 : un étudiant a au plus un stage non terminé
CREATE UNIQUE INDEX uk_stage_actif_par_etudiant
    ON stage (etudiant_id)
    WHERE statut IN ('PLANIFIE', 'EN_COURS');

CREATE INDEX ix_stage_entreprise ON stage (entreprise_id);
