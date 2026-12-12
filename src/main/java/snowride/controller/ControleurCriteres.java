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
            List<String> options = Arrays.asList(
                    "Critère à optimiser", "Niveau maximum des pistes", "Exclure ou accepter un type de remontée",
                    "Durée maximale", "Longueur maximale de descente", "Parcours varié (oui/non)", "Retour");
            int c = vue.choisir("Modifier mes critères", options);
            switch (c) {
                case 0: choisirCritere(); break;
                case 1: choisirNiveau(); break;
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
        List<String> opts = new ArrayList<String>();
        for (TypeRemontee x : v) {
            if (criteres.getTypesExclus().contains(x)) opts.add(x + " (exclu)");
            else opts.add(x + " (accepté)");
        }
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

    private void choisirCritere() {
        Critere[] valeurs = Critere.values();
        List<String> noms = new ArrayList<String>();
        for (Critere x : valeurs) noms.add(x.name());
        criteres.setCritere(valeurs[vue.choisir("Critère à optimiser", noms)]);
    }

    private void choisirNiveau() {
        Niveau[] valeurs = Niveau.values();
        List<String> noms = new ArrayList<String>();
        for (Niveau x : valeurs) noms.add(x.name());
        criteres.setNiveauMax(valeurs[vue.choisir("Niveau maximum accepté", noms)]);
    }
}
