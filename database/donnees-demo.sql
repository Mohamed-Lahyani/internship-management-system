-- Données de démonstration : comptes, entreprises, stages et suivi.
-- À lancer à la main, après le premier démarrage du backend (Flyway doit avoir créé les tables).
-- Ce n'est pas une migration Flyway : ces données ne doivent pas arriver dans une vraie base.
--
-- Mot de passe de tous les comptes de démonstration : Demo2026!
--
-- Rien n'est supprimé ni modifié. Relancer le script n'ajoute pas de doublon.
-- Les dates sont calculées par rapport au jour du lancement.

\set ON_ERROR_STOP on
SET client_encoding = 'UTF8';
SET search_path = public, pg_temp;

BEGIN;

-- Identifiant stable à partir d'un nom lisible, par exemple pg_temp.demo_id('stage-1')
CREATE FUNCTION pg_temp.demo_id(cle TEXT) RETURNS UUID
    LANGUAGE sql IMMUTABLE AS $$ SELECT md5('demo-' || cle)::uuid $$;

-- ---------------------------------------------------------------- Comptes
CREATE TEMP TABLE demo_compte (
    matricule TEXT, type TEXT, nom TEXT, prenom TEXT, email TEXT,
    grade TEXT, niveau TEXT, specialite TEXT, actif BOOLEAN
) ON COMMIT DROP;

INSERT INTO demo_compte VALUES
    ('DEMO-ENS1', 'ENSEIGNANT', 'Trabelsi',  'Hichem', 'hichem.trabelsi@demo.tn', 'Maître assistant',      NULL, NULL, TRUE),
    ('DEMO-ENS2', 'ENSEIGNANT', 'Gharbi',    'Leila',  'leila.gharbi@demo.tn',    'Maître de conférences', NULL, NULL, TRUE),
    ('DEMO-ENS3', 'ENSEIGNANT', 'Mansouri',  'Karim',  'karim.mansouri@demo.tn',  'Assistant',             NULL, NULL, TRUE),
    ('DEMO-ETU1', 'ETUDIANT',   'Ben Salah', 'Yassine','yassine.bensalah@demo.tn', NULL, '3e année ingénieur', 'Génie logiciel', TRUE),
    ('DEMO-ETU2', 'ETUDIANT',   'Jaziri',    'Nour',   'nour.jaziri@demo.tn',      NULL, '3e année ingénieur', 'Génie logiciel', TRUE),
    ('DEMO-ETU3', 'ETUDIANT',   'Khelifi',   'Amine',  'amine.khelifi@demo.tn',    NULL, '3e année ingénieur', 'Informatique décisionnelle', TRUE),
    ('DEMO-ETU4', 'ETUDIANT',   'Hamdi',     'Sarra',  'sarra.hamdi@demo.tn',      NULL, '3e année ingénieur', 'Informatique décisionnelle', TRUE),
    ('DEMO-ETU5', 'ETUDIANT',   'Mejri',     'Omar',   'omar.mejri@demo.tn',       NULL, '2e année ingénieur', 'Génie logiciel', TRUE),
    ('DEMO-ETU6', 'ETUDIANT',   'Bouazizi',  'Ines',   'ines.bouazizi@demo.tn',    NULL, '2e année ingénieur', 'Génie logiciel', TRUE),
    ('DEMO-ETU7', 'ETUDIANT',   'Cherif',    'Mehdi',  'mehdi.cherif@demo.tn',     NULL, '3e année ingénieur', 'Génie logiciel', TRUE),
    ('DEMO-ETU8', 'ETUDIANT',   'Ayari',     'Rania',  'rania.ayari@demo.tn',      NULL, '2e année ingénieur', 'Informatique décisionnelle', TRUE),
    ('DEMO-ETU9', 'ETUDIANT',   'Zouari',    'Firas',  'firas.zouari@demo.tn',     NULL, '3e année ingénieur', 'Génie logiciel', FALSE);

INSERT INTO utilisateur (id, type_utilisateur, matricule, nom, prenom, email, mot_de_passe_hash, actif)
SELECT pg_temp.demo_id(matricule), type, matricule, nom, prenom, email,
       '{bcrypt}$2a$10$2pPduDBNgqa6bvtx4z4hZed/ROkT3HVHBdTsQ92Yj3LeZjsjpXyBy', actif
FROM demo_compte
ON CONFLICT (id) DO NOTHING;

INSERT INTO enseignant (id, grade)
SELECT pg_temp.demo_id(matricule), grade FROM demo_compte WHERE type = 'ENSEIGNANT'
ON CONFLICT (id) DO NOTHING;

INSERT INTO etudiant (id, niveau, specialite)
SELECT pg_temp.demo_id(matricule), niveau, specialite FROM demo_compte WHERE type = 'ETUDIANT'
ON CONFLICT (id) DO NOTHING;

INSERT INTO utilisateur_role (utilisateur_id, role_nom)
SELECT pg_temp.demo_id(matricule), type FROM demo_compte
ON CONFLICT DO NOTHING;

-- ------------------------------------------------------------ Entreprises
INSERT INTO entreprise (id, raison_sociale, ville, secteur_activite, adresse, email, telephone, actif) VALUES
    (pg_temp.demo_id('ent-1'), 'Démo Logiciels',  'Sfax',   'Édition de logiciels', '12 rue des Jasmins',       'contact@logiciels.demo.tn', '70 000 001', TRUE),
    (pg_temp.demo_id('ent-2'), 'Démo Data',       'Tunis',  'Analyse de données',   '45 avenue des Oliviers',   'contact@data.demo.tn',      '70 000 002', TRUE),
    (pg_temp.demo_id('ent-3'), 'Démo Santé',      'Sousse', 'Santé numérique',      '8 rue de la Corniche',     'contact@sante.demo.tn',     '70 000 003', TRUE),
    (pg_temp.demo_id('ent-4'), 'Démo Transport',  'Sfax',   'Logistique',           '3 route du Port',          'contact@transport.demo.tn', '70 000 004', TRUE)
ON CONFLICT (id) DO NOTHING;

-- ----------------------------------------------------------------- Stages
-- Un étudiant a au plus un stage PLANIFIE ou EN_COURS (règle RG02).
INSERT INTO stage (id, sujet, description, date_debut, date_fin, statut, motif_annulation, etudiant_id, entreprise_id, version) VALUES
    (pg_temp.demo_id('stage-1'), 'Plateforme de réservation en ligne',
     'Concevoir et développer une application web de réservation avec Spring Boot et Angular.',
     CURRENT_DATE - 90, CURRENT_DATE + 60, 'EN_COURS', NULL, pg_temp.demo_id('DEMO-ETU1'), pg_temp.demo_id('ent-1'), 0),
    (pg_temp.demo_id('stage-2'), 'Tableau de bord des ventes',
     'Construire un entrepôt de données et des tableaux de bord pour le suivi des ventes.',
     CURRENT_DATE - 60, CURRENT_DATE + 90, 'EN_COURS', NULL, pg_temp.demo_id('DEMO-ETU3'), pg_temp.demo_id('ent-2'), 0),
    (pg_temp.demo_id('stage-3'), 'Prise de rendez-vous médicaux',
     'Développer un module de prise de rendez-vous et de rappels pour des cabinets médicaux.',
     CURRENT_DATE - 14, CURRENT_DATE + 120, 'EN_COURS', NULL, pg_temp.demo_id('DEMO-ETU2'), pg_temp.demo_id('ent-3'), 0),
    (pg_temp.demo_id('stage-4'), 'Prévision de la demande de transport',
     'Étudier et comparer des modèles de prévision à partir de l''historique des livraisons.',
     CURRENT_DATE - 180, CURRENT_DATE - 10, 'TERMINE', NULL, pg_temp.demo_id('DEMO-ETU4'), pg_temp.demo_id('ent-4'), 0),
    (pg_temp.demo_id('stage-5'), 'Suivi des colis sur mobile',
     'Développer une application mobile de suivi des colis pour les chauffeurs.',
     CURRENT_DATE + 15, CURRENT_DATE + 75, 'PLANIFIE', NULL, pg_temp.demo_id('DEMO-ETU5'), pg_temp.demo_id('ent-4'), 0),
    (pg_temp.demo_id('stage-6'), 'Automatisation des tests',
     'Mettre en place des tests automatisés et une intégration continue.',
     CURRENT_DATE, CURRENT_DATE + 60, 'PLANIFIE', NULL, pg_temp.demo_id('DEMO-ETU6'), pg_temp.demo_id('ent-1'), 0),
    (pg_temp.demo_id('stage-7'), 'Gestion de stock',
     'Développer un module de gestion de stock pour un entrepôt.',
     CURRENT_DATE - 40, CURRENT_DATE + 50, 'ANNULE', 'L''entreprise a arrêté le projet.', pg_temp.demo_id('DEMO-ETU7'), pg_temp.demo_id('ent-4'), 0),
    (pg_temp.demo_id('stage-8'), 'Portail interne des ressources humaines',
     'Développer un portail pour les demandes de congé et les documents administratifs.',
     CURRENT_DATE - 45, CURRENT_DATE + 45, 'EN_COURS', NULL, pg_temp.demo_id('DEMO-ETU7'), pg_temp.demo_id('ent-1'), 0)
ON CONFLICT (id) DO NOTHING;

-- ----------------------------------------------------------- Encadrements
-- Le stage 6 n'a pas d'encadrant : il sert à montrer l'affectation.
-- Le stage 8 a changé d'encadrant : l'ancienne affectation reste dans l'historique.
INSERT INTO affectation_encadrement (id, stage_id, enseignant_id, date_affectation, date_fin, version) VALUES
    (pg_temp.demo_id('aff-1'),  pg_temp.demo_id('stage-1'), pg_temp.demo_id('DEMO-ENS1'), CURRENT_DATE - 92,  NULL, 0),
    (pg_temp.demo_id('aff-2'),  pg_temp.demo_id('stage-2'), pg_temp.demo_id('DEMO-ENS2'), CURRENT_DATE - 62,  NULL, 0),
    (pg_temp.demo_id('aff-3'),  pg_temp.demo_id('stage-3'), pg_temp.demo_id('DEMO-ENS1'), CURRENT_DATE - 16,  NULL, 0),
    (pg_temp.demo_id('aff-4'),  pg_temp.demo_id('stage-4'), pg_temp.demo_id('DEMO-ENS2'), CURRENT_DATE - 182, NULL, 0),
    (pg_temp.demo_id('aff-5'),  pg_temp.demo_id('stage-5'), pg_temp.demo_id('DEMO-ENS3'), CURRENT_DATE - 2,   NULL, 0),
    (pg_temp.demo_id('aff-7'),  pg_temp.demo_id('stage-7'), pg_temp.demo_id('DEMO-ENS3'), CURRENT_DATE - 48,  NULL, 0),
    (pg_temp.demo_id('aff-8a'), pg_temp.demo_id('stage-8'), pg_temp.demo_id('DEMO-ENS3'), CURRENT_DATE - 45,  CURRENT_DATE - 25, 1),
    (pg_temp.demo_id('aff-8b'), pg_temp.demo_id('stage-8'), pg_temp.demo_id('DEMO-ENS1'), CURRENT_DATE - 25,  NULL, 0)
ON CONFLICT (id) DO NOTHING;

-- ------------------------------------------------------ Réunions de suivi
INSERT INTO suivi (id, affectation_id, date_heure, mode, ordre_du_jour, compte_rendu, statut, version) VALUES
    (pg_temp.demo_id('suivi-1a'), pg_temp.demo_id('aff-1'), CURRENT_DATE - 80 + TIME '10:00', 'PRESENTIEL',
     'Lancement du stage et lecture du cahier des charges',
     'Le périmètre est validé. L''étudiant complète les exigences non fonctionnelles.', 'REALISE', 1),
    (pg_temp.demo_id('suivi-1b'), pg_temp.demo_id('aff-1'), CURRENT_DATE - 45 + TIME '14:30', 'EN_LIGNE',
     'Revue des diagrammes UML',
     'Le diagramme de classes est cohérent. Les cardinalités sont à préciser.', 'REALISE', 1),
    (pg_temp.demo_id('suivi-1c'), pg_temp.demo_id('aff-1'), CURRENT_DATE - 20 + TIME '09:00', 'PRESENTIEL',
     'Démonstration intermédiaire', NULL, 'ANNULE', 1),
    (pg_temp.demo_id('suivi-1d'), pg_temp.demo_id('aff-1'), CURRENT_DATE + 7 + TIME '10:00', 'PRESENTIEL',
     'Préparation des tests et du rapport', NULL, 'PLANIFIE', 0),
    (pg_temp.demo_id('suivi-2a'), pg_temp.demo_id('aff-2'), CURRENT_DATE - 50 + TIME '11:00', 'EN_LIGNE',
     'Validation des sources de données',
     'Trois sources sont retenues. La qualité des données clients reste à vérifier.', 'REALISE', 1),
    (pg_temp.demo_id('suivi-2b'), pg_temp.demo_id('aff-2'), CURRENT_DATE + 4 + TIME '11:00', 'EN_LIGNE',
     'Revue du modèle en étoile corrigé', NULL, 'PLANIFIE', 0),
    (pg_temp.demo_id('suivi-3a'), pg_temp.demo_id('aff-3'), CURRENT_DATE - 1 + TIME '09:30', 'PRESENTIEL',
     'Premier point sur le cahier des charges', NULL, 'PLANIFIE', 0),
    (pg_temp.demo_id('suivi-4a'), pg_temp.demo_id('aff-4'), CURRENT_DATE - 100 + TIME '15:00', 'PRESENTIEL',
     'Comparaison des modèles de prévision',
     'Deux modèles sont retenus pour la comparaison finale.', 'REALISE', 1),
    (pg_temp.demo_id('suivi-4b'), pg_temp.demo_id('aff-4'), CURRENT_DATE - 20 + TIME '15:00', 'PRESENTIEL',
     'Relecture du rapport',
     'Le rapport est complet. Quelques corrections de forme sont demandées.', 'REALISE', 1),
    (pg_temp.demo_id('suivi-5a'), pg_temp.demo_id('aff-5'), CURRENT_DATE + 16 + TIME '10:00', 'EN_LIGNE',
     'Réunion de lancement', NULL, 'PLANIFIE', 0),
    (pg_temp.demo_id('suivi-7a'), pg_temp.demo_id('aff-7'), CURRENT_DATE - 30 + TIME '10:00', 'PRESENTIEL',
     'Point d''avancement', NULL, 'ANNULE', 1),
    (pg_temp.demo_id('suivi-8a'), pg_temp.demo_id('aff-8a'), CURRENT_DATE - 38 + TIME '10:00', 'PRESENTIEL',
     'Lancement du stage',
     'Les objectifs sont fixés. Le cahier des charges est à rendre.', 'REALISE', 1),
    (pg_temp.demo_id('suivi-8b'), pg_temp.demo_id('aff-8b'), CURRENT_DATE - 18 + TIME '16:00', 'EN_LIGNE',
     'Reprise du dossier avec le nouvel encadrant',
     'Le cahier des charges est relu et validé. La conception peut commencer.', 'REALISE', 1)
ON CONFLICT (id) DO NOTHING;

INSERT INTO observation (id, suivi_id, type, contenu, date_creation) VALUES
    (pg_temp.demo_id('obs-1a'), pg_temp.demo_id('suivi-1a'), 'OBSERVATION',
     'Bonne compréhension du besoin.', CURRENT_DATE - 80 + TIME '11:00'),
    (pg_temp.demo_id('obs-1b'), pg_temp.demo_id('suivi-1b'), 'RECOMMANDATION',
     'Ajouter un diagramme de séquence pour le paiement.', CURRENT_DATE - 45 + TIME '15:30'),
    (pg_temp.demo_id('obs-2a'), pg_temp.demo_id('suivi-2a'), 'RECOMMANDATION',
     'Contrôler les doublons avant de charger l''entrepôt de données.', CURRENT_DATE - 50 + TIME '12:00'),
    (pg_temp.demo_id('obs-4a'), pg_temp.demo_id('suivi-4a'), 'OBSERVATION',
     'La démarche est rigoureuse et bien documentée.', CURRENT_DATE - 100 + TIME '16:00'),
    (pg_temp.demo_id('obs-4b'), pg_temp.demo_id('suivi-4b'), 'RECOMMANDATION',
     'Raccourcir l''introduction et numéroter toutes les figures.', CURRENT_DATE - 20 + TIME '16:00'),
    (pg_temp.demo_id('obs-8b'), pg_temp.demo_id('suivi-8b'), 'OBSERVATION',
     'Le retard du début de stage est rattrapé.', CURRENT_DATE - 18 + TIME '17:00')
ON CONFLICT (id) DO NOTHING;

-- ----------------------------------------------------------- Progressions
-- Stage 1 : 3 étapes validées, « Tests » attend une décision (avec livrable).
-- Stage 2 : la conception a été refusée puis déclarée de nouveau.
-- Stage 3 : l'étape en attente n'a pas de livrable, donc la validation doit être refusée.
-- Stage 4 : les 5 étapes sont validées, donc le stage est terminé.
INSERT INTO progression (id, stage_id, etape, description, pourcentage, date_declaration, statut, commentaire, date_decision, version) VALUES
    (pg_temp.demo_id('prog-1a'), pg_temp.demo_id('stage-1'), 'CAHIER_DES_CHARGES', 'Besoins, acteurs et exigences rédigés.', 100,
     CURRENT_DATE - 78 + TIME '18:00', 'VALIDEE', 'Complet.', CURRENT_DATE - 76 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-1b'), pg_temp.demo_id('stage-1'), 'CONCEPTION', 'Diagrammes de classes, de séquence et de déploiement.', 100,
     CURRENT_DATE - 44 + TIME '18:00', 'VALIDEE', 'Conception claire.', CURRENT_DATE - 42 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-1c'), pg_temp.demo_id('stage-1'), 'REALISATION', 'Réservation, paiement et espace client développés.', 100,
     CURRENT_DATE - 12 + TIME '18:00', 'VALIDEE', 'Fonctionnalités conformes au cahier des charges.', CURRENT_DATE - 10 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-1d'), pg_temp.demo_id('stage-1'), 'TESTS', 'Tests unitaires et tests d''intégration écrits.', 80,
     CURRENT_DATE - 1 + TIME '18:00', 'EN_ATTENTE_VALIDATION', NULL, NULL, 0),
    (pg_temp.demo_id('prog-2a'), pg_temp.demo_id('stage-2'), 'CAHIER_DES_CHARGES', 'Indicateurs et sources de données décrits.', 100,
     CURRENT_DATE - 48 + TIME '18:00', 'VALIDEE', NULL, CURRENT_DATE - 46 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-2b'), pg_temp.demo_id('stage-2'), 'CONCEPTION', 'Première version du modèle de données.', 70,
     CURRENT_DATE - 20 + TIME '18:00', 'REFUSEE', 'La dimension temps manque dans le modèle.', CURRENT_DATE - 18 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-2c'), pg_temp.demo_id('stage-2'), 'CONCEPTION', 'Modèle en étoile corrigé avec la dimension temps.', 100,
     CURRENT_DATE - 2 + TIME '18:00', 'EN_ATTENTE_VALIDATION', NULL, NULL, 0),
    (pg_temp.demo_id('prog-3a'), pg_temp.demo_id('stage-3'), 'CAHIER_DES_CHARGES', 'Première version du cahier des charges.', 60,
     CURRENT_DATE - 2 + TIME '18:00', 'EN_ATTENTE_VALIDATION', NULL, NULL, 0),
    (pg_temp.demo_id('prog-4a'), pg_temp.demo_id('stage-4'), 'CAHIER_DES_CHARGES', 'Objectifs et données disponibles décrits.', 100,
     CURRENT_DATE - 170 + TIME '18:00', 'VALIDEE', NULL, CURRENT_DATE - 168 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-4b'), pg_temp.demo_id('stage-4'), 'CONCEPTION', 'Protocole de comparaison des modèles.', 100,
     CURRENT_DATE - 130 + TIME '18:00', 'VALIDEE', 'Protocole solide.', CURRENT_DATE - 128 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-4c'), pg_temp.demo_id('stage-4'), 'REALISATION', 'Modèles entraînés et comparés.', 100,
     CURRENT_DATE - 70 + TIME '18:00', 'VALIDEE', NULL, CURRENT_DATE - 68 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-4d'), pg_temp.demo_id('stage-4'), 'TESTS', 'Résultats vérifiés sur des données récentes.', 100,
     CURRENT_DATE - 40 + TIME '18:00', 'VALIDEE', NULL, CURRENT_DATE - 38 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-4e'), pg_temp.demo_id('stage-4'), 'RAPPORT', 'Rapport final remis.', 100,
     CURRENT_DATE - 14 + TIME '18:00', 'VALIDEE', 'Très bon travail.', CURRENT_DATE - 12 + TIME '09:00', 1),
    (pg_temp.demo_id('prog-8a'), pg_temp.demo_id('stage-8'), 'CAHIER_DES_CHARGES', 'Processus de congé et documents décrits.', 100,
     CURRENT_DATE - 20 + TIME '18:00', 'VALIDEE', NULL, CURRENT_DATE - 18 + TIME '17:00', 1)
ON CONFLICT (id) DO NOTHING;

-- -------------------------------------------------------------- Livrables
INSERT INTO livrable (id, progression_id, nom, type, url, date_depot)
SELECT pg_temp.demo_id('liv-' || cle), pg_temp.demo_id('prog-' || cle), v.nom, v.type,
       'https://example.com/livrables/' || cle, p.date_declaration + INTERVAL '10 minutes'
FROM (VALUES
    ('1a', 'Cahier des charges',       'RAPPORT'),
    ('1b', 'Dossier de conception',    'RAPPORT'),
    ('1c', 'Code source',              'CODE_SOURCE'),
    ('1d', 'Rapport de tests',         'RAPPORT'),
    ('2a', 'Cahier des charges',       'RAPPORT'),
    ('2b', 'Modèle de données v1',     'AUTRE'),
    ('2c', 'Modèle de données v2',     'AUTRE'),
    ('4a', 'Cahier des charges',       'RAPPORT'),
    ('4b', 'Protocole de comparaison', 'RAPPORT'),
    ('4c', 'Code des modèles',         'CODE_SOURCE'),
    ('4d', 'Résultats des tests',      'RAPPORT'),
    ('4e', 'Présentation finale',      'PRESENTATION'),
    ('8a', 'Cahier des charges',       'RAPPORT')
) AS v (cle, nom, type)
JOIN progression p ON p.id = pg_temp.demo_id('prog-' || v.cle)
ON CONFLICT (id) DO NOTHING;

COMMIT;

-- Contrôle : nombre total de lignes dans la base
SELECT 'enseignants' AS donnees, count(*) AS total FROM enseignant
UNION ALL SELECT 'etudiants',    count(*) FROM etudiant
UNION ALL SELECT 'entreprises',  count(*) FROM entreprise
UNION ALL SELECT 'stages',       count(*) FROM stage
UNION ALL SELECT 'reunions',     count(*) FROM suivi
UNION ALL SELECT 'observations', count(*) FROM observation
UNION ALL SELECT 'progressions', count(*) FROM progression
UNION ALL SELECT 'livrables',    count(*) FROM livrable;
