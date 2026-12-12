# SnowRide – Résultats des tests

Les tests sont écrits avec JUnit 5 (dossier `test/`) et lancés depuis la racine du projet. Ils ont été exécutés le 12/12/2026 : **52 tests lancés, 52 réussis, 0 échec, durée totale 457 ms**.

Pour chaque test, le résultat attendu a été calculé à la main à partir des fichiers de données. Le résultat obtenu est celui que donne le programme. Les figures reprennent la sortie réelle de l'application en console (saisies de l'utilisateur en bleu clair, résultats en jaune).

Rappel du calcul des durées (domaines `petitval` et `valperdu`) :
- **piste** : longueur / vitesse du niveau. Les vitesses sont de 200 m/min pour une verte, 300 pour une bleue, 400 pour une rouge et 500 pour une noire.
- **remontée** : durée du trajet + temps d'attente.

![Figure 1 – Exécution des 52 tests JUnit](images/BILAN.png)

*Figure 1 – Exécution de l'ensemble des tests JUnit : les 52 tests sont au vert. TI-02 affiche son temps mesuré.*

---

## Tableau récapitulatif des 10 tests détaillés

| N° | Test | Catégorie | Résultat attendu | Résultat obtenu | Verdict |
|---|---|---|---|---|---|
| 1 | TU-02 Durée d'une remontée | Unitaire | R2 = 10 min | 10 min | ✅ Conforme |
| 2 | TC-07 Point inexistant | Chargement | Chargement refusé (S3, P9) | Refusé, ligne 4 de `pistes.txt` | ✅ Conforme |
| 3 | TA-01 Itinéraire le plus rapide | Algorithme | S1, S3 – 8 min | S1, S3 – 8 min | ✅ Conforme |
| 4 | TA-07 Dijkstra vs Floyd-Warshall | Algorithme | Mêmes coûts pour toutes les paires | 3 × 3136 paires identiques | ✅ Conforme (écart de 3·10⁻¹⁴, voir §4) |
| 5 | TA-08 Accessibilité valperdu | Algorithme | V1, V2 / V3 / V4 | V1, V2 / V3 / V4 | ✅ Conforme |
| 6 | TA-09 Débit maximal | Algorithme | 1200/h (R1), puis 1800/h (R2) | 1200/h (R1), puis 1800/h (R2) | ✅ Conforme |
| 7 | TE-01 Fermeture de S3 | État | S1, S4, S5 – 12 min | S1, S4, S5 – 12 min | ✅ Conforme |
| 8 | TF-03 Itinéraire selon le niveau | Fonctionnel | S2, S4, S5 – 17 min | S2, S4, S5 – 17 min | ✅ Conforme |
| 9 | TF-07 Simulation de fermeture | Fonctionnel | P2, P3 perdus, R1 reste ouverte | P2, P3 perdus, R1 ouverte | ✅ Conforme |
| 10 | TL-01 Aucun itinéraire | Cas limite | Message clair, pas de plantage | « Aucun itinéraire de V1 à V4… » | ✅ Conforme |

---

## 1. TU-02 – Durée d'une remontée avec attente

| | |
|---|---|
| **Objectif** | Vérifier que la durée d'une remontée tient compte du temps d'attente, et pas seulement du temps de trajet. |
| **Données / procédure** | Remontée R2 (Télésiège du Sommet) : trajet de 7 min, attente de 3 min. Appel de `r2.duree(vitesses)`. |
| **Résultat attendu** | 7 + 3 = **10 min**. |
| **Résultat obtenu** | **10 min**. La console affiche aussi R1 = 8 min (6 + 2) et R3 = 6 min (5 + 1). |
| **Interprétation** | Aucun écart. L'attente est bien ajoutée. C'est important pour Dijkstra : une remontée avec une longue file d'attente sera évitée si une autre solution existe. |

![Figure 2 – TU-02](images/TU-02.png)

*Figure 2 – Liste des pistes et remontées ouvertes de Petitval. Les durées des remontées incluent l'attente (R2 : 10 min).*

## 2. TC-07 – Fichier qui référence un point inexistant

| | |
|---|---|
| **Objectif** | Vérifier qu'un domaine incohérent est refusé avec un message précis, au lieu de faire planter le programme. |
| **Données / procédure** | Dossier `donnees/invalides/05_reference_inexistante` : dans `pistes.txt`, la piste S3 arrive au point **P9**, qui n'existe pas dans `points.txt`. |
| **Résultat attendu** | Une `DonneesIncoherentesException` dont le message cite S3 et P9. Aucun domaine n'est chargé. |
| **Résultat obtenu** | Message affiché : « chargement refusé – pistes.txt, ligne 4 : le segment S3 utilise le point P9 qui n'existe pas ». Le programme revient au menu de choix du domaine. |
| **Interprétation** | Aucun écart. Le message donne même plus que demandé : le nom du fichier et le numéro de ligne (la ligne 4, puisque la ligne 1 est l'en-tête). L'utilisateur peut donc corriger le fichier directement. |

![Figure 3 – TC-07](images/TC-07.png)

*Figure 3 – Chargement refusé d'un domaine contenant une référence vers un point inexistant.*

## 3. TA-01 – Itinéraire le plus rapide de P3 à P1

| | |
|---|---|
| **Objectif** | Vérifier que Dijkstra renvoie bien l'itinéraire de durée minimale. |
| **Données / procédure** | Domaine `petitval`, départ P3 (Sommet), arrivée P1 (Village), critère « durée ». |
| **Résultat attendu** | Chemins possibles : S1 + S3 = 3 + 5 = **8 min** ; S1 + S4 + S5 = 12 min ; S6 + S5 = 13 min ; S2 + S3 = 13 min. Le minimum est **S1, S3 en 8 min**. |
| **Résultat obtenu** | **S1, S3 – 8 min**, 3500 m à ski, 2 descentes, 0 remontée. |
| **Interprétation** | Aucun écart. L'algorithme préfère la noire S1 (rapide) à la bleue S2, plus longue, ce qui est logique puisque le critère est la durée et qu'aucune restriction de niveau n'est donnée (voir TF-03). |

![Figure 4 – TA-01](images/TA-01.png)

*Figure 4 – Recherche de l'itinéraire le plus rapide de P3 à P1.*

## 4. TA-07 – Dijkstra comparé à Floyd-Warshall sur grandecombe

| | |
|---|---|
| **Objectif** | Valider Dijkstra sur un grand domaine en le comparant à un second algorithme indépendant (Floyd-Warshall, Cormen chap. 25.2), écrit uniquement pour les tests. |
| **Données / procédure** | Domaine `grandecombe` (56 points, 86 segments). Pour chacun des 3 critères et pour **toutes** les paires (départ, arrivée), soit 56 × 56 = 3136 paires, on compare le coût du chemin de Dijkstra à la distance de Floyd-Warshall. |
| **Résultat attendu** | Le même coût pour chaque paire. Quand Floyd-Warshall ne trouve aucun chemin, Dijkstra doit aussi renvoyer « aucun chemin ». |
| **Résultat obtenu** | 3 × 3136 comparaisons, toutes égales. Écart maximal : **0** en longueur et en nombre de remontées, **2,8 · 10⁻¹⁴ min** en durée. |
| **Interprétation** | Le petit écart sur la durée ne vient pas d'une erreur : c'est l'arrondi des nombres à virgule (`double`). Les deux algorithmes additionnent les mêmes durées dans un ordre différent, et l'ordre change le dernier chiffre. C'est pour ça que le test compare avec une tolérance de 10⁻⁶. Les deux méthodes donnent donc les mêmes résultats. |

![Figure 5 – TA-07](images/TA-07.png)

*Figure 5 – TA-07 réussi, avec le détail des comparaisons pour chaque critère.*

## 5. TA-08 – Accessibilité avec un secteur sans retour (valperdu)

| | |
|---|---|
| **Objectif** | Vérifier que l'analyse d'accessibilité (BFS depuis les points d'accès + BFS sur le graphe inversé) classe correctement les points. |
| **Données / procédure** | Domaine `valperdu` : le téléski T2 (V3 → V4) est **fermé**. V3 n'est atteint que par la piste D2, et V4 n'est atteint que par T2. |
| **Résultat attendu** | Accessibles avec retour : **V1, V2**. Atteignable sans retour : **V3** (on y descend, mais T2 est fermé et on ne peut plus repartir). Inatteignable : **V4**. |
| **Résultat obtenu** | Accessibles : V1, V2 – Sans retour : V3 – Inatteignables : V4. Le programme donne aussi deux avertissements dès le chargement. |
| **Interprétation** | Aucun écart. Le BFS inversé détecte bien le cas du « piège » (V3), qu'un simple parcours depuis la station ne verrait pas. |

![Figure 6 – TA-08](images/TA-08.png)

*Figure 6 – Analyse d'accessibilité du domaine Valperdu dans le menu gestionnaire.*

## 6. TA-09 – Débit maximal de P1 à P3 (Edmonds-Karp)

| | |
|---|---|
| **Objectif** | Vérifier le calcul du flot maximal et de la coupe minimale (les remontées qui limitent le débit), puis l'effet d'une hausse de capacité. |
| **Données / procédure** | Domaine `petitval`, de P1 à P3. Le seul chemin qui monte vraiment est R1 (1200/h) suivi de R2 (1800/h). R3 mène à B1, d'où l'on ne peut que redescendre. On teste ensuite R1 à 2000/h, en simulation. |
| **Résultat attendu** | Débit = min(1200, 1800) = **1200/h**, limité par **R1**. Avec R1 à 2000/h : min(2000, 1800) = **1800/h**, limité par **R2**. La capacité réelle de R1 dans le domaine doit rester à 1200. |
| **Résultat obtenu** | 1200 skieurs/h (R1), puis 1800 skieurs/h (R2). R1 vaut toujours 1200 dans le domaine. |
| **Interprétation** | Aucun écart. On retrouve le théorème flot max / coupe min : le goulot d'étranglement se déplace de R1 vers R2 quand on augmente R1. Le gestionnaire peut donc savoir quelle remontée améliorer en premier. |

![Figure 7 – TA-09](images/TA-09.png)

*Figure 7 – Analyse de capacité, puis simulation d'une hausse de capacité de R1.*

## 7. TE-01 – Itinéraire après la fermeture de S3

| | |
|---|---|
| **Objectif** | Vérifier qu'un segment fermé n'est plus utilisé par la recherche d'itinéraire. |
| **Données / procédure** | `petitval` : le gestionnaire ferme S3, puis un usager cherche l'itinéraire le plus rapide de P3 à P1. |
| **Résultat attendu** | Sans S3, les chemins restants sont S1 + S4 + S5 = 3 + 3 + 6 = **12 min** ; S6 + S5 = 13 min ; S2 + S4 + S5 = 17 min. Le meilleur est **S1, S4, S5 en 12 min**. |
| **Résultat obtenu** | **S1, S4, S5 – 12 min**, 3300 m. |
| **Interprétation** | Aucun écart. Le meilleur trajet passe de 8 min (TA-01) à 12 min. Le changement fait par le gestionnaire est bien vu tout de suite par l'usager, puisque les deux profils partagent le même domaine. |

![Figure 8 – TE-01](images/TE-01.png)

*Figure 8 – Fermeture de S3 par le gestionnaire, puis nouvelle recherche côté usager.*

## 8. TF-03 – Itinéraire selon le niveau du skieur

| | |
|---|---|
| **Objectif** | Vérifier qu'un débutant n'est guidé que sur des pistes de son niveau. |
| **Données / procédure** | `petitval`, P3 → P1, critère « durée », niveaux autorisés : VERTE,BLEUE. S1 (noire), S3 et S6 (rouges) sont donc interdites. |
| **Résultat attendu** | Seul chemin possible : S2 + S4 + S5 = 8 + 3 + 6 = **17 min**. |
| **Résultat obtenu** | **S2, S4, S5 – 17 min**, 4200 m. |
| **Interprétation** | Aucun écart. Le trajet est plus long que celui de TA-01 (17 min au lieu de 8), et c'est le prix de la sécurité : le programme ne propose aucune piste trop difficile, même si elle est plus rapide. |

![Figure 9 – TF-03](images/TF-03.png)

*Figure 9 – Recherche d'itinéraire limitée aux pistes vertes et bleues.*

## 9. TF-07 – Étudier l'impact d'une fermeture avant de la faire

| | |
|---|---|
| **Objectif** | Vérifier que le gestionnaire peut simuler une fermeture sans modifier le domaine. |
| **Données / procédure** | `petitval`, simulation de la fermeture de R1 (Télécabine du Village). |
| **Résultat attendu** | Sans R1, depuis P1 on ne peut plus monter qu'à B1 par R3. **P2 et P3 deviennent inaccessibles**. Après la simulation, R1 doit toujours être **ouverte**. |
| **Résultat obtenu** | Accessibles avant : P1, P2, P3, B1 – après : P1, B1 – points perdus : **P2, P3**. Le message « l'état du domaine n'a pas été modifié » s'affiche, et le test vérifie que R1 est encore ouverte. |
| **Interprétation** | Aucun écart. La simulation ferme R1 le temps du calcul, puis remet son état d'origine (dans un bloc `finally`, donc même en cas d'erreur). Cela permet de prendre la décision avant de fermer la remontée pour de vrai. |

![Figure 10 – TF-07](images/TF-07.png)

*Figure 10 – Simulation de la fermeture de R1 : P2 et P3 seraient perdus.*

## 10. TL-01 – Aucun itinéraire possible

| | |
|---|---|
| **Objectif** | Vérifier que le programme gère proprement une demande impossible. |
| **Données / procédure** | `valperdu`, itinéraire de V1 à V4. V4 n'est atteignable que par T2, qui est fermé. |
| **Résultat attendu** | Aucun chemin renvoyé, un message explicite et un retour au menu, sans exception. |
| **Résultat obtenu** | « Aucun itinéraire de V1 à V4 avec ces critères et l'état actuel du domaine. », puis retour au menu usager. |
| **Interprétation** | Aucun écart. Le résultat est cohérent avec TA-08, qui classait déjà V4 comme inatteignable. Le message rappelle à l'usager que la cause peut être une fermeture ou un filtre de niveau trop strict. |

![Figure 11 – TL-01](images/TL-01.png)

*Figure 11 – Demande d'itinéraire impossible vers V4.*

---

## Bilan

Les 10 tests détaillés, comme les 52 tests de la suite, donnent le résultat attendu. Le seul écart mesuré (2,8 · 10⁻¹⁴ min dans TA-07) vient de l'arrondi des calculs en virgule flottante, pas d'une erreur de l'algorithme. TI-02 mesure aussi les performances : le chargement de grandecombe suivi de 100 recherches prend 3 ms, bien en dessous de la limite de 1 seconde fixée par le test.
