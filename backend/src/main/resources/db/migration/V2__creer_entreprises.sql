CREATE TABLE entreprise (
    id               UUID         PRIMARY KEY,
    raison_sociale   VARCHAR(100) NOT NULL,
    ville            VARCHAR(60)  NOT NULL,
    secteur_activite VARCHAR(80)  NOT NULL,
    adresse          VARCHAR(200) NOT NULL,
    email            VARCHAR(120) NOT NULL,
    telephone        VARCHAR(20)  NOT NULL,
    actif            BOOLEAN      NOT NULL
);

-- Unicité sans tenir compte des majuscules : « Sofrecom, Tunis » = « SOFRECOM, tunis »
CREATE UNIQUE INDEX uk_entreprise_nom_ville
    ON entreprise (upper(raison_sociale), upper(ville));
