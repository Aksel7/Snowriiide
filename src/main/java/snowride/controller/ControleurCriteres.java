package snowride.controller;

import snowride.algo.Critere;
import snowride.model.*;
import snowride.view.Vue;
import java.util.*;

/**
 * UC9 : définition des critères de recherche d'une session. Une valeur qui rendrait les critères
 * incohérents (par exemple exclure tous les types de remontées) est refusée et l'ancienne valeur est gardée.
 */
public class ControleurCriteres {
    private final Vue vue;
    private final Criteres criteres;

    public ControleurCriteres(Vue vue, Criteres criteres) {
        this.vue = vue;
        this.criteres = criteres;
    }

    public void lancer() {
        while (true) {
            vue.afficherCriteres(criteres);
            int c = vue.choisir("Modifier mes critères", List.of(
                    "Critère à optimiser", "Niveau maximum des pistes", "Exclure ou accepter un type de remontée",
                    "Durée maximale", "Longueur maximale de descente", "Parcours varié (oui/non)", "Retour"));
            switch (c) {
                case 0: {
                    Critere[] v = Critere.values();
                    criteres.setCritere(v[vue.choisir("Critère à optimiser", noms(v))]);
                    break;
                }
                case 1: {
                    Niveau[] v = Niveau.values();
                    criteres.setNiveauMax(v[vue.choisir("Niveau maximum accepté", noms(v))]);
                    break;
                }
                case 2: basculerType(); break;
                case 3: criteres.setDureeMax(vue.saisirEntier("Durée maximale en secondes (0 = aucune)", 0, 86_400)); break;
                case 4: criteres.setLongueurMax(vue.saisirEntier("Longueur maximale en mètres (0 = aucune)", 0, 1_000_000)); break;
                case 5: criteres.setParcoursVarie(!criteres.isParcoursVarie()); break;
                default: return;
            }
        }
    }

    private void basculerType() {
        TypeRemontee[] v = TypeRemontee.values();
        List<String> opts = new ArrayList<>();
        for (TypeRemontee t : v) opts.add(t + (criteres.getTypesExclus().contains(t) ? " (exclu)" : " (accepté)"));
        TypeRemontee t = v[vue.choisir("Type de remontée à basculer", opts)];
        if (criteres.getTypesExclus().remove(t)) { vue.afficherMessage(t + " de nouveau accepté."); return; }
        criteres.getTypesExclus().add(t);
        try {
            criteres.valider();
            vue.afficherMessage(t + " exclu.");
        } catch (IllegalStateException e) {
            criteres.getTypesExclus().remove(t);
            vue.afficherErreur(e.getMessage() + " Modification annulée.");
        }
    }

    private static List<String> noms(Enum<?>[] v) {
        List<String> l = new ArrayList<>();
        for (Enum<?> e : v) l.add(e.name());
        return l;
    }
}
