CREATE TABLE role (
    nom         VARCHAR(30)  PRIMARY KEY,
    description VARCHAR(150) NOT NULL
);

CREATE TABLE utilisateur (
    id                UUID         PRIMARY KEY,
    type_utilisateur  VARCHAR(20)  NOT NULL,
    matricule         VARCHAR(20)  NOT NULL,
    nom               VARCHAR(50)  NOT NULL,
    prenom            VARCHAR(50)  NOT NULL,
    email             VARCHAR(120) NOT NULL,
    mot_de_passe_hash VARCHAR(100) NOT NULL,
    actif             BOOLEAN      NOT NULL,
    CONSTRAINT uk_utilisateur_matricule UNIQUE (matricule),
    CONSTRAINT uk_utilisateur_email UNIQUE (email),
    CONSTRAINT ck_utilisateur_email_minuscules CHECK (email = lower(email)),
    CONSTRAINT ck_utilisateur_type
        CHECK (type_utilisateur IN ('ETUDIANT', 'ENSEIGNANT', 'ADMINISTRATEUR'))
);

CREATE TABLE etudiant (
    id         UUID        PRIMARY KEY REFERENCES utilisateur (id),
    niveau     VARCHAR(30) NOT NULL,
    specialite VARCHAR(80) NOT NULL
);

CREATE TABLE enseignant (
    id    UUID        PRIMARY KEY REFERENCES utilisateur (id),
    grade VARCHAR(50) NOT NULL
);

CREATE TABLE administrateur (
    id UUID PRIMARY KEY REFERENCES utilisateur (id)
);

CREATE TABLE utilisateur_role (
    utilisateur_id UUID        NOT NULL REFERENCES utilisateur (id),
    role_nom       VARCHAR(30) NOT NULL REFERENCES role (nom),
    PRIMARY KEY (utilisateur_id, role_nom)
);

INSERT INTO role (nom, description) VALUES
    ('ADMIN', 'Administrateur pédagogique'),
    ('ENSEIGNANT', 'Enseignant encadrant'),
    ('ETUDIANT', 'Étudiant stagiaire');
