# CHANGELOG — SnowRide (Projet Théorie des graphes ING2)

Suivi chronologique des livrables entre Aksel, Gabriel et Maxence, du 2 novembre au 7 décembre 2026, structuré selon les jalons du projet (`src/`, `donnees/`, `test/`).

## [v1.0.0] — Rendu final (7 décembre 2026)

### 2026-12-07 — Aksel
- `chore(release): assemblage du livrable final, jeux de données et résultats de tests`
- Fichiers : `CHANGELOG.md`, `donnees/grandecombe/*`, `test/TestsFonctionnels.java`, `test/TestsIntegration.java`

## Semaine 5 — Implémentation Java, Rendu 4 & Extension (30 novembre au 6 décembre 2026)

### 2026-12-06 — Maxence
- `test(suite): ajout des tests de cas limites, d'état, fonctionnels et d'intégration`
- Fichiers : `test/TestsCasLimites.java`, `test/TestsEtat.java`, `test/TestsFonctionnels.java`, `test/TestsIntegration.java`

### 2026-12-03 — Gabriel
- `feat(extension): implémentation de l'analyse de capacité et des rapports d'accessibilité, capacité et impact`
- Fichiers : `src/snowride/algo/AnalyseCapacite.java`, `src/snowride/algo/RapportAccessibilite.java`, `src/snowride/algo/RapportCapacite.java`, `src/snowride/algo/RapportImpact.java`

### 2026-11-30 — Aksel
- `test(data): ajout des jeux de données invalides 01 à 11 et du domaine grandecombe`
- Fichiers : `donnees/grandecombe/*`, `donnees/invalides/01_sans_pistes/*` à `donnees/invalides/11_sans_acces/*`

## [v0.3.0] — Semaine 4 : Rendu 3 & Implémentation Java (23 au 29 novembre 2026)

### 2026-11-28 — Maxence
- `feat(mvc): branchement de Main, des contrôleurs usager/gestionnaire et des tests d'algorithmes`
- Fichiers : `src/snowride/Main.java`, `src/snowride/controleur/ControleurUsager.java`, `src/snowride/controleur/ControleurGestionnaire.java`, `test/TestsAlgorithmes.java`

### 2026-11-26 — Gabriel
- `feat(algo): implémentation de PlusCourtChemin, Accessibilite, RechercheMulticritere et RechercheParcours`
- Fichiers : `src/snowride/algo/Chemin.java`, `src/snowride/algo/Contraintes.java`, `src/snowride/algo/Critere.java`, `src/snowride/algo/PlusCourtChemin.java`, `src/snowride/algo/Accessibilite.java`, `src/snowride/algo/RechercheMulticritere.java`, `src/snowride/algo/RechercheParcours.java`

### 2026-11-23 — Aksel
- `feat(data): ajout de LecteurCsv, ChargeurDomaine, ValidateurDomaine et GestionEtat`
- Fichiers : `src/snowride/donnees/LecteurCsv.java`, `src/snowride/donnees/ChargeurDomaine.java`, `src/snowride/donnees/ValidateurDomaine.java`, `src/snowride/donnees/GestionEtat.java`

## [v0.2.0] — Semaine 3 : Rendu 2 — Modèle conceptuel (16 au 22 novembre 2026)

### 2026-11-21 — Maxence
- `feat(ui): ajout de Vue, VueConsole, Saisies et ControleurPrincipal`
- Fichiers : `src/snowride/vue/Vue.java`, `src/snowride/vue/VueConsole.java`, `src/snowride/controleur/Saisies.java`, `src/snowride/controleur/ControleurPrincipal.java`

### 2026-11-19 — Gabriel
- `feat(model): ajout des arêtes Piste, Remontee, Segment, TypeRemontee et de Domaine`
- Fichiers : `src/snowride/modele/Piste.java`, `src/snowride/modele/Remontee.java`, `src/snowride/modele/Segment.java`, `src/snowride/modele/TypeRemontee.java`, `src/snowride/modele/Domaine.java`

### 2026-11-16 — Gabriel
- `feat(model): création des entités de base Point, Batiment, Etat et Niveau`
- Fichiers : `src/snowride/modele/Point.java`, `src/snowride/modele/Batiment.java`, `src/snowride/modele/Etat.java`, `src/snowride/modele/Niveau.java`

## [v0.1.0] — Semaine 2 : Rendu 1 & Organisation du dépôt (9 au 15 novembre 2026)

### 2026-11-15 — Aksel
- `feat(data): ajout des jeux de données minimal, petitval et valperdu et de TestsChargement`
- Fichiers : `donnees/minimal/*`, `donnees/petitval/*`, `donnees/valperdu/*`, `test/TestsChargement.java`

### 2026-11-12 — Aksel
- `chore(repo): initialisation des packages et du socle d'exceptions`
- Fichiers : `src/snowride/exceptions/DonneesIncoherentesException.java`, `src/snowride/exceptions/FormatFichierException.java`, `src/snowride/exceptions/SaisieInvalideException.java`

### 2026-11-10 — Maxence
- `test(init): mise en place du harnais de tests unitaires (Outils, VueTest, TestsUnitaires)`
- Fichiers : `test/Outils.java`, `test/VueTest.java`, `test/TestsUnitaires.java`

## Semaine 1 — Rendu 1 : Analyse des besoins (2 au 8 novembre 2026)

### 2026-11-06 — Gabriel
- `docs(specs): formalisation des cas d'utilisation et de la modélisation préliminaire du graphe`

### 2026-11-03 — Aksel
- `docs(cdc): rédaction du cahier des charges initial et du planning Gantt`
```[cite: 1]