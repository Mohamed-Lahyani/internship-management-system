CREATE TABLE affectation_encadrement (
    id               UUID   PRIMARY KEY,
    stage_id         UUID   NOT NULL REFERENCES stage (id),
    enseignant_id    UUID   NOT NULL REFERENCES enseignant (id),
    date_affectation DATE   NOT NULL,
    date_fin         DATE,
    version          BIGINT NOT NULL,
    CONSTRAINT ck_affectation_dates CHECK (date_fin >= date_affectation)
);

-- RG05 : un stage a au plus un encadrant actif (date_fin vide = affectation active)
CREATE UNIQUE INDEX uk_affectation_active_par_stage
    ON affectation_encadrement (stage_id)
    WHERE date_fin IS NULL;

CREATE INDEX ix_affectation_enseignant ON affectation_encadrement (enseignant_id);
