# CHANGELOG — SnowRide (Projet Théorie des graphes ING2)

Suivi chronologique des livrables entre Aksel, Gabriel et Maxence, du 2 novembre au 7 décembre 2026 (`src/`, `donnees/`, `test/`).

## [v1.0.0] — Rendu final, Rendu 4 & Extension (30 novembre au 7 décembre 2026)

- `2026-12-07` (lun.) **Aksel** — `chore(release):` préparation de l'archive finale v1.0.0 — `CHANGELOG.md`
- `2026-12-07` (lun.) **Maxence** — `style(ui):` alignement mineur de l'affichage console avant archivage — `src/snowride/vue/VueConsole.java`
- `2026-12-06` (dim.) **Aksel** — `fix(data):` retouche mineure d'un message d'erreur de colonne dans ChargeurDomaine — `src/snowride/donnees/ChargeurDomaine.java`
- `2026-12-06` (dim.) **Maxence** — `test(suite):` ajout de TestsCasLimites, TestsFonctionnels et TestsIntegration — `test/TestsCasLimites.java, test/TestsFonctionnels.java, test/TestsIntegration.java`
- `2026-12-05` (sam.) **Maxence** — `test(algo):` ajout de TestsAlgorithmes et TestsEtat — `test/TestsAlgorithmes.java, test/TestsEtat.java`
- `2026-12-05` (sam.) **Gabriel** — `fix(algo):` ajustement de normaliser lorsque min et max sont égaux — `src/snowride/algo/RechercheMulticritere.java`
- `2026-12-05` (sam.) **Aksel** — `test(data):` ajout des cas invalides 07_niveau_inconnu à 11_sans_acces — `donnees/invalides/07_niveau_inconnu/* .. 11_sans_acces/*`
- `2026-12-04` (ven.) **Aksel** — `test(data):` ajout des cas invalides 01_sans_pistes à 06_longueur_negative — `donnees/invalides/01_sans_pistes/* .. 06_longueur_negative/*`
- `2026-12-04` (ven.) **Maxence** — `feat(main):` branchement du point d'entrée Main — `src/snowride/Main.java`
- `2026-12-03` (jeu.) **Maxence** — `feat(controleur):` ajout de ControleurGestionnaire et RapportImpact — `src/snowride/controleur/ControleurGestionnaire.java, src/snowride/algo/RapportImpact.java`
- `2026-12-03` (jeu.) **Gabriel** — `feat(extension):` calcul de débit maximal dans AnalyseCapacite et RapportCapacite — `src/snowride/algo/AnalyseCapacite.java, src/snowride/algo/RapportCapacite.java`
- `2026-12-02` (mer.) **Aksel** — `feat(data):` ajout du domaine complet grandecombe — `donnees/grandecombe/*`
- `2026-12-01` (mar.) **Gabriel** — `feat(algo):` calcul du front de Pareto et compromis pondéré dans RechercheMulticritere — `src/snowride/algo/RechercheMulticritere.java`
- `2026-12-01` (mar.) **Maxence** — `feat(controleur):` ajout de ControleurUsager (consultation, itinéraire, parcours) — `src/snowride/controleur/ControleurUsager.java`
- `2026-11-30` (lun.) **Gabriel** — `feat(algo):` implémentation de RechercheParcours — `src/snowride/algo/RechercheParcours.java`

## [v0.3.0] — Rendu 3 & Implémentation Java (23 au 29 novembre 2026)

- `2026-11-29` (dim.) **Aksel** — `test(data):` ajout des jeux petitval et valperdu et de TestsChargement — `donnees/petitval/*, donnees/valperdu/*, test/TestsChargement.java`
- `2026-11-28` (sam.) **Maxence** — `feat(controleur):` routage des menus dans ControleurPrincipal — `src/snowride/controleur/ControleurPrincipal.java`
- `2026-11-28` (sam.) **Gabriel** — `feat(algo):` ajout de Accessibilite et RapportAccessibilite — `src/snowride/algo/Accessibilite.java, src/snowride/algo/RapportAccessibilite.java`
- `2026-11-28` (sam.) **Aksel** — `feat(state):` lecture et sauvegarde de l'état d'ouverture dans GestionEtat — `src/snowride/donnees/GestionEtat.java`
- `2026-11-27` (ven.) **Maxence** — `feat(ui):` mise en place de VueConsole et des menus principaux — `src/snowride/vue/VueConsole.java`
- `2026-11-27` (ven.) **Aksel** — `feat(data):` vérification de cohérence du graphe dans ValidateurDomaine — `src/snowride/donnees/ValidateurDomaine.java`
- `2026-11-26` (jeu.) **Gabriel** — `feat(algo):` implémentation de PlusCourtChemin avec départage secondaire — `src/snowride/algo/PlusCourtChemin.java`
- `2026-11-25` (mer.) **Aksel** — `feat(data):` ajout de lirePistes, lireRemontees et contrôle d'état dans ChargeurDomaine — `src/snowride/donnees/ChargeurDomaine.java`
- `2026-11-24` (mar.) **Gabriel** — `feat(algo):` ajout des structures Critere, Contraintes et Chemin — `src/snowride/algo/Critere.java, src/snowride/algo/Contraintes.java, src/snowride/algo/Chemin.java`
- `2026-11-23` (lun.) **Aksel** — `feat(data):` implémentation de lireParametres et lirePoints dans ChargeurDomaine — `src/snowride/donnees/ChargeurDomaine.java`

## [v0.2.0] — Rendu 2 : Modèle conceptuel (16 au 22 novembre 2026)

- `2026-11-22` (dim.) **Maxence** — `test(model):` premières assertions sur les entités du domaine — `test/TestsUnitaires.java`
- `2026-11-21` (sam.) **Gabriel** — `fix(model):` ajustement d'un accesseur sur Remontee — `src/snowride/modele/Remontee.java`
- `2026-11-21` (sam.) **Maxence** — `feat(controleur):` ajout de l'utilitaire Saisies pour la lecture sécurisée — `src/snowride/controleur/Saisies.java`
- `2026-11-21` (sam.) **Gabriel** — `feat(model):` agrégation des sommets et arcs dans Domaine — `src/snowride/modele/Domaine.java`
- `2026-11-20` (ven.) **Aksel** — `feat(io):` lecture ligne par ligne et filtrage des commentaires dans LecteurCsv — `src/snowride/donnees/LecteurCsv.java`
- `2026-11-19` (jeu.) **Gabriel** — `feat(model):` ajout de Segment, Piste et Remontee — `src/snowride/modele/Segment.java, src/snowride/modele/Piste.java, src/snowride/modele/Remontee.java`
- `2026-11-18` (mer.) **Maxence** — `feat(ui):` définition du contrat d'interface Vue — `src/snowride/vue/Vue.java`
- `2026-11-17` (mar.) **Gabriel** — `feat(model):` ajout de Point et Batiment — `src/snowride/modele/Point.java, src/snowride/modele/Batiment.java`
- `2026-11-16` (lun.) **Gabriel** — `feat(model):` ajout des types de base Etat, Niveau et TypeRemontee — `src/snowride/modele/Etat.java, src/snowride/modele/Niveau.java, src/snowride/modele/TypeRemontee.java`

## [v0.1.0] — Rendu 1 & Organisation du dépôt (9 au 15 novembre 2026)

- `2026-11-15` (dim.) **Aksel** — `chore(release):` gel des livrables du rendu 1 et de la structure du dépôt
- `2026-11-14` (sam.) **Gabriel** — `fix(specs):` correction d'une ambiguïté sur le sens des pistes descendantes
- `2026-11-14` (sam.) **Aksel** — `feat(data):` ajout du jeu de données minimal pour valider le format — `donnees/minimal/*`
- `2026-11-14` (sam.) **Maxence** — `test(ui):` ajout de la doublure d'affichage pour les essais console — `test/VueTest.java`
- `2026-11-13` (ven.) **Aksel** — `feat(exceptions):` ajout des exceptions de format fichier et de saisie invalide — `src/snowride/exceptions/FormatFichierException.java, src/snowride/exceptions/SaisieInvalideException.java`
- `2026-11-12` (jeu.) **Aksel** — `chore(repo):` création de l'arborescence des packages snowride — `src/snowride/exceptions/DonneesIncoherentesException.java`
- `2026-11-11` (mer.) **Gabriel** — `docs(specs):` ajustement des critères de coût (durée, longueur, remontées)
- `2026-11-09` (lun.) **Maxence** — `chore(tests):` préparation du squelette de vérification hors framework — `test/Outils.java`

## Analyse des besoins (2 au 8 novembre 2026)

- `2026-11-07` (sam.) **Aksel** — `docs(data):` brouillon du format des fichiers points, pistes et remontées
- `2026-11-07` (sam.) **Gabriel** — `docs(graphe):` définition des sommets, arcs orientés et pondérations du domaine
- `2026-11-05` (jeu.) **Maxence** — `docs(cdc):` précision des scénarios d'erreur et contraintes de saisie console
- `2026-11-04` (mer.) **Gabriel** — `docs(specs):` première liste des cas d'utilisation usager et gestionnaire
- `2026-11-02` (lun.) **Aksel** — `docs(cdc):` initialisation du cahier des charges et du planning Gantt
```[cite: 1]
