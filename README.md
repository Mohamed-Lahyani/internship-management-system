# Gestion des stages et du suivi des étudiants

Application web qui permet à un établissement universitaire de gérer les étudiants en stage, les entreprises d'accueil, les enseignants encadrants et les étapes du suivi.

Mini-projet du module *Architectures logicielles évoluées : framework Spring*, encadré par M. Mohamed Zayani.
Institut International de Technologie (IIT), Sfax, année universitaire 2026/2027.

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [État d'avancement](#état-davancement)
- [Technologies](#technologies)
- [Architecture](#architecture)
- [Installation](#installation)
- [Connexion et rôles](#connexion-et-rôles)
- [Tests](#tests)
- [Base de données](#base-de-données)
- [Travail en équipe](#travail-en-équipe)
- [Problèmes fréquents](#problèmes-fréquents)

## Fonctionnalités

| Acteur | Ce qu'il peut faire |
|---|---|
| Administrateur pédagogique | Gérer les étudiants, les enseignants et les entreprises, affecter un encadrant, consulter les stages et leurs statistiques |
| Enseignant encadrant | Consulter ses étudiants, gérer les réunions de suivi, ajouter des observations et des recommandations, valider ou refuser une étape |
| Étudiant stagiaire | Consulter son stage, déclarer son avancement, déposer les liens de ses livrables, consulter les observations |

### Principales règles métier

- Un étudiant ne peut avoir qu'un seul stage non terminé à la fois.
- Un stage ne démarre que si un encadrant lui est affecté.
- Un stage comporte cinq étapes, validées dans l'ordre : cahier des charges, conception, réalisation, tests, rapport.
- Une étape ne peut être validée que si au moins un livrable a été déposé.
- Seul l'encadrant actuel du stage peut valider ou refuser une étape.
- Le stage se termine automatiquement quand la cinquième étape est validée.

## État d'avancement

| Partie | Responsable | État |
|---|---|---|
| Services métier, entités JPA, repositories, migrations | Mohamed Lahyani | Réalisé |
| Docker et tests de persistance | Mohamed Lahyani | Réalisé |
| Socle de sécurité (connexion et rôles) | Mohamed Lahyani | Réalisé |
| Pages Thymeleaf et contrôleurs MVC (SSR) | Farah | Réalisé |
| Contrôleurs REST, DTO et interface Angular (CSR) | Emna | Réalisé |

Les fonctionnalités ci-dessus sont disponibles dans les deux interfaces.

## Technologies

| Domaine | Choix |
|---|---|
| Langage | Java 21 |
| Framework | Spring Boot 4.2.0 (Spring MVC, Spring Data JPA, Spring Security, Bean Validation) |
| Base de données | PostgreSQL 17, migrations avec Flyway |
| Interface SSR | Thymeleaf |
| Interface CSR | Angular 22, servi par nginx dans Docker |
| Tests | JUnit, Testcontainers |
| Construction | Maven, avec le wrapper fourni (`mvnw.cmd`) |
| Consultation de la base | pgAdmin 4 |
| Déploiement | Docker et Docker Compose |

## Architecture

Le backend est un monolithe organisé en couches. Il a deux points d'entrée séparés, qui appellent la même couche service. Chaque règle métier n'est donc écrite qu'une fois.

```text
       SSR (Farah)                      CSR (Emna)

       Navigateur                       Angular 22
           |                                |
           | formulaires, pages HTML        | requêtes HTTP, JSON
           v                                v
   Contrôleurs MVC                  Contrôleurs REST
   + vues Thymeleaf                 + DTO
           |                                |
           +---------------+----------------+
                           |
                           v
                        service          règles métier, transactions
                           |
                           v
                       repository        accès aux données
                           |
                           v
                     PostgreSQL 17
```

Les contrôleurs MVC et les contrôleurs REST sont des classes différentes, dans des paquetages différents :

| | Contrôleurs MVC (SSR) | Contrôleurs REST (CSR) |
|---|---|---|
| Annotation | `@Controller` | `@RestController` |
| Réponse | Le nom d'une vue Thymeleaf, transformée en HTML par le serveur | Un DTO, converti en JSON |
| Affichage | Fait par le serveur | Fait par Angular dans le navigateur |
| Adresses | `/admin`, `/enseignant`, `/etudiant` | `/api/...` |
| Paquetage | `controller.mvc` | `controller.rest`, avec les DTO dans `dto` |
| Responsable | Farah | Emna |

Autres paquetages :

| Paquetage (`com.iit.internship`) | Rôle |
|---|---|
| `model` | Entités JPA et énumérations |
| `repository` | Interfaces Spring Data |
| `service` | Interfaces `IXxxService`, implémentations `XxxServiceImpl` et données d'entrée |
| `service.validation` | Règles à respecter pour valider une étape |
| `security` | Connexion et droits d'accès par rôle |
| `config` | Horloge, encodage des mots de passe, premier administrateur |
| `exception` | Erreurs métier, traduites en messages à l'écran (MVC) ou en codes HTTP (REST) |

### Choix de conception

- **SOLID** : il y a un service par sujet, et les services dépendent d'interfaces injectées par constructeur.
- **Strategy** : chaque condition de validation d'une étape est une classe qui implémente `RegleValidation`. Pour ajouter une condition, on ajoute une classe sans modifier le service.
- **ACID** : les services sont transactionnels. Valider la dernière étape et terminer le stage réussissent ensemble ou échouent ensemble. Un verrouillage optimiste (`@Version`) empêche deux modifications simultanées de s'écraser.

### Organisation du dépôt

```text
internship-management-system/
├── backend/          application Spring Boot et son Dockerfile
├── frontend/         application Angular et son Dockerfile
├── database/         données de démonstration
├── compose.yml       PostgreSQL, backend, Angular et pgAdmin
├── .env.example      modèle de configuration
└── README.md
```

## Installation

Les commandes sont écrites pour **Windows CMD**.

### Prérequis

- Git
- Docker Desktop, démarré
- JDK 21, avec `JAVA_HOME` qui pointe vers lui (inutile si vous lancez tout avec Docker)
- Node.js 24.15 ou plus récent (inutile si vous lancez tout avec Docker)

Il n'est pas nécessaire d'installer Maven ni PostgreSQL.

### 1. Récupérer le projet

```bat
git clone https://github.com/Mohamed-Lahyani/internship-management-system.git
cd internship-management-system
```

### 2. Créer le fichier de configuration

```bat
copy .env.example .env
notepad .env
```

| Variable | Rôle | Valeur d'exemple |
|---|---|---|
| `DB_NAME` | Nom de la base | `internship_db` |
| `DB_USER` | Utilisateur de la base | `ims_user` |
| `DB_PASSWORD` | Mot de passe de la base | à changer |
| `DB_PORT` | Port de PostgreSQL sur votre poste | `5433` |
| `ADMIN_EMAIL` | Email du premier administrateur | `admin@iit.tn` |
| `ADMIN_PASSWORD` | Son mot de passe, de 8 à 72 caractères | à changer |
| `PGADMIN_EMAIL` | Email de connexion à pgAdmin | `admin@iit.tn` |
| `PGADMIN_PASSWORD` | Son mot de passe, 6 caractères au minimum | à changer |
| `PGADMIN_PORT` | Port de pgAdmin sur votre poste | `5050` |
| `FRONTEND_PORT` | Port d'Angular sur votre poste | `4200` |

Les trois variables `PGADMIN_*` sont facultatives. Sans elles, pgAdmin utilise `admin@iit.tn`, le mot de passe de la base et le port 5050. `FRONTEND_PORT` est aussi facultative : sans elle, Angular utilise le port 4200.

Changez les trois mots de passe **avant** le premier démarrage. Le fichier `.env` contient des secrets : il est ignoré par Git et ne doit jamais être commité.

### 3. Lancer l'application

**Option A : tout avec Docker.** Une seule commande lance la base, le backend, Angular et pgAdmin.

```bat
docker compose up -d
```

Les images du backend et d'Angular sont reconstruites à chaque lancement, donc vos modifications du code sont prises en compte. Le premier lancement prend quelques minutes.

**Option B : la base et pgAdmin dans Docker, le backend avec Maven et Angular avec Node.js.** C'est le plus pratique pour développer.

```bat
docker compose up -d --wait postgres pgadmin
cd backend
mvnw.cmd spring-boot:run
```

Puis, dans une deuxième fenêtre, à la racine du projet :

```bat
cd frontend
npm ci
npm start
```

Les deux options utilisent les ports 8080 et 4200 : n'en lancez qu'une à la fois. Pour passer de A à B, arrêtez d'abord les conteneurs concernés avec `docker compose stop frontend backend`.

### 4. Vérifier

```bat
docker compose ps
```

Les services doivent être `healthy`, ce qui peut prendre une minute.

| Adresse | Contenu |
|---|---|
| <http://localhost:8080/actuator/health> | État du backend, `UP` attendu |
| <http://localhost:8080> | Interface SSR (Thymeleaf) |
| <http://localhost:4200> | Interface CSR (Angular) |
| <http://localhost:5050> | pgAdmin |

### 5. Remplir la base (facultatif)

Le script `database/donnees-demo.sql` ajoute des comptes, des entreprises, des stages et leur suivi. À la racine du projet, quand les services sont `healthy` :

```bat
docker exec -i ims-postgres sh -c "psql -q -U $POSTGRES_USER -d $POSTGRES_DB" < database\donnees-demo.sql
```

Le mot de passe des comptes de démonstration est écrit au début du script. Vous pouvez le relancer sans créer de doublons. Ne l'utilisez pas sur une vraie base.

### 6. Arrêter

Avec l'option B, arrêtez d'abord le backend et Angular avec `Ctrl+C`. Puis, à la racine du projet :

```bat
docker compose down
```

Les données de la base sont conservées dans le volume Docker `ims-pgdata`, et les réglages de pgAdmin dans `ims-pgadmin`.

## Connexion et rôles

Au démarrage, si la base ne contient aucun administrateur, l'application en crée un avec `ADMIN_EMAIL` et `ADMIN_PASSWORD`. Le même compte fonctionne dans les deux interfaces : <http://localhost:8080/login> et <http://localhost:4200/connexion>. L'administrateur crée ensuite les comptes des enseignants et des étudiants.

Dans un même navigateur, les deux interfaces partagent la session. Pour utiliser deux comptes en même temps, ouvrez une fenêtre de navigation privée.

| Rôle | Pages | API |
|---|---|---|
| `ADMIN` | `/admin/**` | `/api/admin/**` |
| `ENSEIGNANT` | `/enseignant/**` | `/api/enseignant/**` |
| `ETUDIANT` | `/etudiant/**` | `/api/etudiant/**` |

Pour l'API, la connexion se fait avec `POST /api/login` et la déconnexion avec `POST /api/logout`. L'API répond par des codes HTTP (204, 401, 403), sans redirection. La protection CSRF est active, y compris pour l'API. Les mots de passe sont enregistrés hachés.

## Tests

Docker Desktop doit être démarré, car les tests d'intégration lancent un vrai PostgreSQL avec Testcontainers. Ils n'utilisent pas la base de développement.

```bat
cd backend
mvnw.cmd test
```

Le projet compte 54 tests. Ils couvrent les entités, la persistance, les services métier, la sécurité et un cas des contrôleurs MVC.

## Base de données

Le schéma est créé par Flyway au démarrage, à partir des scripts de `backend/src/main/resources/db/migration`. Hibernate vérifie seulement que les entités correspondent aux tables.

Un script déjà fusionné ne doit plus être modifié. Pour changer le schéma, ajoutez un nouveau script avec le numéro suivant, par exemple `V7__ajouter_xxx.sql`.

### Consulter la base avec pgAdmin

Ouvrez <http://localhost:5050> et connectez-vous avec `PGADMIN_EMAIL` et `PGADMIN_PASSWORD`. Le serveur « Gestion des stages » est déjà enregistré : ouvrez-le dans l'arbre de gauche, sans saisir le mot de passe de la base. Les tables sont dans `Databases`, `internship_db`, `Schemas`, `public`, `Tables`.

pgAdmin sert à consulter les données. Pour changer le schéma, passez toujours par une migration Flyway.

Avec un autre outil installé sur votre poste : hôte `localhost`, port `5433`, puis les valeurs `DB_NAME`, `DB_USER` et `DB_PASSWORD` de votre `.env`.

## Travail en équipe

La branche `main` reste stable. Chaque tâche a sa branche et passe par une Pull Request relue par un autre membre.

```bat
git switch main
git pull
git switch -c feature/nom-de-la-tache
```

Avant d'ouvrir la Pull Request, lancez les tests, puis :

```bat
git push -u origin feature/nom-de-la-tache
gh pr create --base main
```

La dernière commande utilise [GitHub CLI](https://cli.github.com/). Vous pouvez aussi ouvrir la Pull Request sur le site de GitHub.

## Problèmes fréquents

| Problème | Solution |
|---|---|
| `failed to connect to the docker API` | Démarrez Docker Desktop et attendez que le moteur soit prêt. |
| Le port 5433 est déjà utilisé | Changez `DB_PORT` dans `.env`, puis relancez. |
| Le port 5050 est déjà utilisé | Ajoutez `PGADMIN_PORT=5051` dans `.env`, puis relancez. |
| Le port 4200 est déjà utilisé | Arrêtez `npm start` s'il tourne encore, ou ajoutez `FRONTEND_PORT=4300` dans `.env`, puis relancez. |
| Le port 8080 est déjà utilisé | Arrêtez l'autre programme, ou l'autre option de lancement. |
| Maven n'utilise pas Java 21 | Vérifiez avec `mvnw.cmd -v`, puis corrigez `JAVA_HOME`. |
| Mot de passe de la base refusé après une modification de `.env` | PostgreSQL garde le mot de passe du premier démarrage. Remettez l'ancien, ou recréez la base avec `docker compose down -v`. **Cette commande efface toutes les données.** |
| pgAdmin refuse un mot de passe modifié dans `.env` | pgAdmin garde aussi celui du premier démarrage. Recréez seulement pgAdmin, sans toucher à la base : `docker compose rm -s -f -v pgadmin`, `docker volume rm internship-management-system_ims-pgadmin`, puis `docker compose up -d`. |
| Un conteneur `ims-adminer` reste d'une ancienne version | Lancez une fois `docker compose up -d --remove-orphans`. |
