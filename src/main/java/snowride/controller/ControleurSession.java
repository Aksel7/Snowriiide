package snowride.controller;

import snowride.model.*;
import snowride.view.Vue;
import java.util.*;

/**
 * Base commune aux contrôleurs d'une session : saisie contrôlée d'un point ou d'un segment.
 * Les identifiants sont vérifiés ici, avant d'appeler un algorithme.
 */
abstract class ControleurSession {
    protected final Vue vue;
    protected final Session session;
    protected final Domaine domaine;

    protected ControleurSession(Vue vue, Session session) {
        this.vue = vue;
        this.session = session;
        this.domaine = session.getDomaine();
    }

    /** Lance le menu de la session jusqu'au choix « Retour ». */
    public abstract void lancer();

    /**
     * Demande un point jusqu'à obtenir un identifiant connu.
     * « ? » affiche la liste des points ; une saisie vide annule.
     * @return le point, ou null si l'utilisateur annule
     */
    protected Point demanderPoint(String role) {
        while (true) {
            String id = vue.saisirTexte(role + " (identifiant, ? pour la liste, vide pour annuler)");
            if (id.isEmpty()) return null;
            if (id.equals("?")) {
                String liste = "";
                for (Point point : domaine.getPoints()) {
                    if (!liste.isEmpty()) liste = liste + ", ";
                    liste = liste + point;
                }
                vue.afficherMessage("Points : " + liste);
                continue;
            }
            Point p = domaine.trouverPoint(id);
            if (p == null) p = domaine.trouverPoint(id.toUpperCase(Locale.ROOT));
            if (p != null) return p;
            vue.afficherErreur("Point « " + id + " » inconnu dans " + domaine.getNom() + ". Tapez ? pour la liste.");
        }
    }

    /**
     * Demande une piste ou une remontée jusqu'à obtenir un identifiant connu.
     * @return le segment, ou null si l'utilisateur annule
     */
    protected Segment demanderSegment(String role) {
        while (true) {
            String id = vue.saisirTexte(role + " (identifiant, ? pour la liste, vide pour annuler)");
            if (id.isEmpty()) return null;
            if (id.equals("?")) {
                vue.afficherSegments("Pistes et remontées", domaine.getSegments());
                continue;
            }
            Segment s = domaine.trouverSegment(id);
            if (s == null) s = domaine.trouverSegment(id.toUpperCase(Locale.ROOT));
            if (s != null) return s;
            vue.afficherErreur("Piste ou remontée « " + id + " » inconnue. Tapez ? pour la liste.");
        }
    }
}
