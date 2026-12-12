package snowride.controleur;

import snowride.algo.*;
import snowride.modele.*;
import snowride.donnees.GestionEtat;
import snowride.vue.Vue;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Actions d'un gestionnaire : consulter tout le domaine, ouvrir ou fermer un segment,
 * étudier l'accessibilité et l'impact d'une fermeture, analyser la capacité, sauvegarder l'état.
 */
public class ControleurGestionnaire {
    private final Vue vue;
    private final Domaine domaine;
    private final Path dossier;
    private final Saisies saisies;

    /** @param dossier dossier du domaine (pour sauvegarder etat.txt) */
    public ControleurGestionnaire(Vue vue, Domaine domaine, Path dossier) {
        this.vue = vue;
        this.domaine = domaine;
        this.dossier = dossier;
        this.saisies = new Saisies(vue, domaine);
    }

    /** Boucle du menu gestionnaire. */
    public void lancer() {
        List<String> options = List.of("Consulter tout le domaine", "Ouvrir ou fermer une piste / remontée",
                "Analyser l'accessibilité", "Étudier les conséquences d'une fermeture (simulation)",
                "Analyser la capacité entre deux points", "Sauvegarder l'état", "Retour");
        while (true) {
            int choix = vue.choisir("Menu gestionnaire – " + domaine.getNom(), options);
            switch (choix) {
                case 0: consulter(); break;
                case 1: changerEtat(); break;
                case 2: vue.afficherAccessibilite(new Accessibilite(domaine).analyser()); break;
                case 3: simulerFermeture(); break;
                case 4: analyserCapacite(); break;
                case 5: sauvegarder(); break;
                default: return;
            }
        }
    }

    public void consulter() {
        vue.afficherPoints(domaine.getPoints());
        vue.afficherSegments("Pistes", domaine.getPistes(), domaine.getVitesses());
        vue.afficherSegments("Remontées", domaine.getRemontees(), domaine.getVitesses());
    }

    /** Inverse l'état du segment choisi (ouvert -> fermé ou fermé -> ouvert). */
    public void changerEtat() {
        Segment s = saisies.segment("Piste ou remontée à ouvrir/fermer");
        if (s == null) return;
        if (s.estOuvert()) s.fermer(); else s.ouvrir();
        vue.afficherMessage(s.getId() + " (" + s.getNom() + ") est maintenant "
                + (s.estOuvert() ? "ouvert" : "fermé") + ".");
    }

    public void simulerFermeture() {
        Segment s = saisies.segment("Segment dont on simule la fermeture");
        if (s == null) return;
        vue.afficherImpact(new Accessibilite(domaine).simulerFermeture(s));
    }

    public void analyserCapacite() {
        Point a = saisies.point("Point de départ");
        if (a == null) return;
        Point b = saisies.point("Point d'arrivée");
        if (b == null) return;
        AnalyseCapacite ac = new AnalyseCapacite(domaine);
        vue.afficherCapacite(ac.debitMax(a, b));
        String id = vue.lireTexte("Tester une nouvelle capacité pour une remontée ? (identifiant, vide = non)");
        if (id == null || id.isEmpty()) return;
        Segment s;
        try {
            s = domaine.trouverSegment(id);
        } catch (Exception e) {
            vue.afficherErreur(e.getMessage());
            return;
        }
        if (!(s instanceof Remontee)) {
            vue.afficherErreur(s.getId() + " n'est pas une remontée");
            return;
        }
        Double cap = saisies.nombre("Nouvelle capacité (skieurs/h)", 1);
        if (cap == null) return;
        vue.afficherMessage("Avec " + s.getId() + " à " + cap.intValue() + " skieurs/h :");
        vue.afficherCapacite(ac.debitMax(a, b, Map.of(s.getId(), cap.intValue())));
    }

    public void sauvegarder() {
        try {
            new GestionEtat().sauvegarder(domaine, dossier.resolve("etat.txt"));
            vue.afficherMessage("État sauvegardé dans " + dossier.resolve("etat.txt"));
        } catch (IOException e) {
            vue.afficherErreur("sauvegarde impossible : " + e.getMessage());
        }
    }
}
