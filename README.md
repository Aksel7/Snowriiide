# Snowriiide

## ⛷️ SNOWRIDE : GESTION D'UN DOMAINE SKIABLE EN JAVA

![Langage](https://img.shields.io/badge/langage-Java-orange)
![Projet](https://img.shields.io/badge/projet-ING2%20Th%C3%A9orie%20des%20graphes-blue)
![Statut](https://img.shields.io/badge/statut-rendu%20final-green)

---

## 📖 Description du Projet

Projet de **Théorie des graphes** (ING2, semestre 1, 2026-2027) : une application Java qui simule la gestion d'un domaine skiable et aide les usagers à s'y déplacer.

Le domaine (pistes, remontées mécaniques, services) est **modélisé par des graphes**. Les gestionnaires mettent à jour l'état du domaine, les usagers recherchent des itinéraires et des parcours de glisse selon leurs critères. Le projet met en pratique la théorie des graphes, la programmation orientée objet et le patron **MVC**.

📅 Rendu final : **07/12/2026** · Soutenances : semaine du **14/12/2026**

---

## ✨ Fonctionnalités Principales

* **Gestion du domaine** : consulter le domaine, ouvrir/fermer une piste ou une remontée, étudier l'impact d'une fermeture sur l'accessibilité des zones.
* **Consultation usagers** : pistes et remontées disponibles en temps réel.
* **Recherche d'itinéraire** entre deux points du domaine.
* **Parcours de glisse**, avec ou sans retour au point de départ.
* **Critères multiples** : niveau des pistes, type de remontées, durée, longueur, état du domaine.
* **Multi-domaines** : chargement de plusieurs domaines depuis des fichiers texte.
* **Robustesse** : gestion des erreurs de saisie et des données incohérentes (exceptions).
* **Capacité des remontées** (évolution du besoin, rendu 3) : débit maximal entre deux points (flot maximal, Edmonds-Karp), goulots d'étranglement (coupe minimale), simulation d'une amélioration.
* **Extension : itinéraires multicritères** : front de Pareto (algorithme de Martins) sur durée, longueur et nombre de remontées, puis choix du compromis selon les poids de l'usager.

---

## 🛠️ Technologies Utilisées

* **Langage** : Java
* **Architecture** : programmation orientée objet, design pattern **MVC**
* **Interface** : console (mode de base)
* **Build et tests** : Maven, JUnit 5
* **Documentation** : Javadoc

---

## 🗂️ Structure du Dépôt

```
src/main/java/snowride/
  model/        classes métier (domaine, pistes, remontées, graphe)
  algo/         algorithmes d'itinéraires et de parcours
  io/           chargement et validation des fichiers de données
  controller/   contrôleurs (MVC) : principal, usager, gestionnaire, critères
  view/         interface Vue + VueConsole (seule classe qui lit le clavier)
src/test/java/snowride/   tests
data/domaines/            fichiers de données des domaines skiables
docs/livrables/           cahier des charges, diagrammes, plan de tests
```

---

## 🚀 Installation et Démarrage

### Prérequis

Vérifier qu'un JDK est installé (Java 17 ou plus recommandé) :

```bash
java -version
javac -version
```

### Compilation et exécution

À lancer depuis la racine du projet (le programme lit `data/domaines`).

```bash
# avec Maven
mvn package            # compile, lance les tests, crée target/snowride-1.0.jar
java -jar target/snowride-1.0.jar

# sans Maven
javac -encoding UTF-8 -d out $(find src/main/java -name "*.java")
java -cp out snowride.Main            # ou : java -cp out snowride.Main chemin/vers/domaines
```

Sous Windows, si les accents s'affichent mal : `chcp 65001` avant de lancer, ou `java -Dstdout.encoding=UTF-8 ...`.

### Tests

```bash
mvn test
```

Les tests suivent le plan du rendu 4 (identifiants TU, TC, TA, TE, TI, TF, TL dans les `@DisplayName`) :

| Classe de test | Contenu |
|---|---|
| `ModeleTest` | TU : classes du modèle |
| `ChargementTest` | TC : chargement, validation, anomalies du rendu 4 (vitesse 0, BOM, espaces) |
| `AlgorithmesTest` | TA : Dijkstra (comparé à Floyd-Warshall), accessibilité, parcours, débit max, multicritère |
| `EtatDomaineTest` | TE : résultats après fermeture, réouverture, sauvegarde |
| `IntegrationTest` | TI : sessions partagées, fausse vue (MVC) |
| `ConsoleTest` | TF et TL : scénarios rejoués dans la vraie console |

`ConsoleTest` écrit la trace de chaque scénario dans `target/scenarios-console/` : ce sont les affichages à reprendre pour les captures du rendu final.

### Formats des fichiers

Un dossier par domaine dans `data/domaines/` (UTF-8, `;` comme séparateur, `#` pour les commentaires, une ligne d'en-tête) :

| Fichier | Contenu |
|---|---|
| `domaine.txt` | `cle=valeur` : `nom`, `version_format`, `vitesse_VERTE` … `vitesse_NOIRE` (m/s, > 0) |
| `points.txt` | `id;nom;type;altitude_m;acces` (type : POINT, RESTAURANT, SALLE_HORS_SAC, SANITAIRES ; acces : 0/1) |
| `pistes.txt` | `id;nom;depart;arrivee;niveau;longueur_m;etat_initial` |
| `remontees.txt` | `id;nom;depart;arrivee;type;duree_s;attente_s;etat_initial;capacite_h` |
| `etat.txt` (facultatif) | `type;id;etat` : écrit par le gestionnaire, réappliqué au chargement |

Jeux fournis : `petitval` (calculs à la main), `grandecombe` (56 points), `valperdu` (zones isolées, point sans retour), `minimal` (1 point, 0 segment), `invalides/` (12 dossiers avec un défaut chacun).

---

## 👥 Équipe

* Gabriel
* Maxence
* Aksel

---

## 🔀 Workflow Git

* Une branche par fonctionnalité (`feature/...`), fusion dans `main` via pull request.
* Commits réguliers, chacun avec son propre compte : l'historique sert de preuve de participation dans le rendu final.
