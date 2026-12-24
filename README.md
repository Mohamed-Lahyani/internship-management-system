# CookNote

Application mobile de recettes, liste de courses et carnet de cuisine, destinée aux étudiants qui cuisinent avec un petit budget.

L'application est entièrement locale : elle n'utilise ni backend ni appel réseau.

> Projet en cours de développement. L'avancement réel est suivi dans [docs/TRACEABILITY.md](docs/TRACEABILITY.md).

## Choix techniques

| Élément        | Choix                                              |
| -------------- | -------------------------------------------------- |
| Type de projet | React Native CLI 0.88.2                            |
| Langage        | TypeScript strict, avec `noUncheckedIndexedAccess` |
| Navigation     | React Navigation 7                                 |
| État           | Zustand                                            |
| Stockage local | MMKV                                               |
| Caméra et QR   | VisionCamera                                       |
| Tests          | Jest                                               |

**Pourquoi React Native CLI ?** Le projet utilise plusieurs modules natifs (MMKV, VisionCamera, bootsplash). La CLI donne un accès direct au dossier `android/` pour les configurer.

**Pourquoi React Navigation ?** Les écrans et leurs paramètres sont déclarés explicitement en TypeScript (`ParamList`), et la bibliothèque s'intègre directement dans un projet CLI.

## Installation

Prérequis : Node.js 22.13 ou plus, JDK 17 et SDK Android. Les versions exactes sont dans [docs/ENVIRONMENT.md](docs/ENVIRONMENT.md).

```bat
git clone https://github.com/Mohamed-Lahyani/CookNote.git
cd CookNote
npm ci
```

## Lancement sur Android

Brancher un téléphone avec le débogage USB activé, puis :

```bat
adb reverse tcp:8081 tcp:8081
npx react-native run-android --active-arch-only
```

## Vérifications

```bat
npx tsc --noEmit
npm run lint
npm test
```

## Captures d'écran

À ajouter lorsque les écrans seront réalisés.

## Répartition des tâches

Projet réalisé en monôme par Mohamed Lahyani.
