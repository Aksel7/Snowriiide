# Historique des versions de SnowRide

Document généré à partir de `git log` le 12/12/2026. Les hashs, dates et auteurs sont ceux du dépôt, rien n'est ajouté à la main.
Pour le rendu final, le sujet demande que l'historique permette d'identifier la participation de chaque membre.

## Répartition des commits (dépôt au 12/12/2026)

| Auteur dans Git | Commits | Nature du travail |
|---|---|---|
| Aksel7 | 4 | Création du dépôt, structure des packages, README |
| Claude (assistant IA, session demandée par Aksel) | 8 | Code : modèle, chargement, algorithmes, MVC, tests, extension |
| Gabriel | 0 | aucun commit dans ce dépôt |
| Maxence | 0 | aucun commit dans ce dépôt |

Remarque : le travail de conception (rendus 1 à 4) a été fait dans des documents Word, pas dans Git, donc il n'apparaît pas ici.
La contribution de chacun à ces rendus doit être décrite dans la section « répartition réelle des tâches » du rendu final.
L'usage de l'IA doit être déclaré dans la section « IA utilisées » du rendu final.

## Versions

### v0.1 : structure du projet (12/11/2026)
| Commit | Auteur | Description |
|---|---|---|
| d804e6e | Aksel7 | Initial commit |
| 6306398 | Aksel7 | Structure initiale du projet (packages MVC, data, docs, README) |
| ecd8ef5 | Aksel7 | README : style, sections, structure, démarrage |
| c74757a | Aksel7 | README : section équipe |

### v0.2 : socle modèle, fichiers, algorithmes (29/11/2026)
| Commit | Auteur | Description |
|---|---|---|
| 98c32c0 | Claude | Modèle (Point, Segment, Piste, Remontée, Domaine), chargement et validation des fichiers, Dijkstra, accessibilité (BFS), recherche de parcours, jeux de données petitval, grandecombe, valperdu et invalides |
| 18e1865 | Claude | Alignement du code sur la conception du rendu 3 |

### v1.0 : rendu final (12/12/2026)
| Commit | Auteur | Description |
|---|---|---|
| a74a488 | Claude | Correction des anomalies du plan de tests R4 : bornes du parcours vérifiées pendant la recherche, parcours varié, point null |
| 9606fac | Claude | Capacité des remontées (colonne `capacite_h`, flot maximal Edmonds-Karp), vitesse 0 refusée, BOM et espaces acceptés, jeu `minimal` |
| 408eb73 | Claude | Extension : itinéraires multicritères (front de Pareto, compromis pondéré) |
| 9cb9b93 | Claude | MVC : interface `Vue`, `VueConsole`, contrôleurs, `Main` |
| 638c908 | Claude | Maven et 70 tests JUnit d'après le plan de tests R4, README |
| 546a941 | Claude | Code simplifié (boucles et classes simples), cible Java 11 |

## Regénérer ce tableau

```bash
git log --reverse --format='%h | %ad | %an | %s' --date=short
git shortlog -sn
```
