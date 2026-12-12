package snowride.controller;

import snowride.algo.*;
import snowride.model.*;
import snowride.view.Vue;
import java.util.*;

/**
 * Menu de l'usager : consultation des éléments ouverts, recherche d'itinéraire et de parcours,
 * itinéraires de compromis (extension multicritère) et définition des critères de la session.
 */
public class ControleurUsager extends ControleurSession {
    private final PlusCourtChemin pcc = new PlusCourtChemin();
    private final RechercheParcours parcours = new RechercheParcours();
    private final RechercheMulticritere multi = new RechercheMulticritere();

    public ControleurUsager(Vue vue, Session session) {
        super(vue, session);
    }

    @Override
    public void lancer() {
        while (true) {
            List<String> options = Arrays.asList(
                    "Consulter les pistes et remontées ouvertes",
                    "Rechercher un itinéraire entre deux points",
                    "Rechercher un parcours de glisse",
                    "Itinéraires de compromis multicritères (extension)",
                    "Définir mes critères",
                    "Retour");
            int c = vue.choisir("Menu usager (" + session.getNom() + ")", options);
            switch (c) {
                case 0: consulter(); break;
                case 1: itineraire(); break;
                case 2: parcours(); break;
                case 3: compromis(); break;
                case 4: new ControleurCriteres(vue, session.getCriteres()).lancer(); break;
                default: return;
            }
        }
    }

    /** UC6 : éléments disponibles, en temps réel. */
    private void consulter() {
        List<Segment> pistes = new ArrayList<Segment>();
        List<Segment> remontees = new ArrayList<Segment>();
        for (Segment s : domaine.getSegments()) {
            if (!s.estOuvert()) continue;
            if (s.estPiste()) pistes.add(s);
            else remontees.add(s);
        }
        vue.afficherTitre("Éléments ouverts sur " + domaine.getNom());
        vue.afficherSegments("Pistes ouvertes", pistes);
        vue.afficherSegments("Remontées ouvertes", remontees);
    }

    /** UC7 : itinéraire optimal selon le critère de la session, en respectant filtres et bornes. */
    void itineraire() {
        Point a = demanderPoint("Point de départ");
        if (a == null) return;
        Point b = demanderPoint("Point d'arrivée");
        if (b == null) return;
        Criteres c = session.getCriteres();
        Filtre f = Filtre.depuis(c);
        try {
            Itineraire it;
            if (c.getDureeMax() == 0 && c.getLongueurMax() == 0) {
                it = pcc.calculer(domaine, a, b, c.getCritere(), f);
            } else {
                // avec des bornes, le Dijkstra simple ne suffit pas : on cherche dans le front de Pareto
                it = multi.meilleurSousBornes(multi.frontPareto(domaine, a, b, f), c.getCritere(),
                        c.getDureeMax(), c.getLongueurMax());
            }
            if (it == null) vue.afficherAucunResultat("aucun itinéraire de " + a + " à " + b
                    + " avec vos critères (éléments fermés, niveau maximum " + c.getNiveauMax()
                    + ", remontées exclues, bornes de durée ou de longueur).");
            else vue.afficherChemin(it);
        } catch (IllegalStateException | IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    /** UC8 : parcours de N descentes, avec ou sans retour au départ. */
    void parcours() {
        Point a = demanderPoint("Point de départ");
        if (a == null) return;
        Criteres c = session.getCriteres();
        c.setNbDescentes(vue.saisirEntier("Nombre de descentes", 1, 20));
        boolean retour = vue.confirmer("Revenir au point de départ ?");
        try {
            Parcours p = parcours.chercher(domaine, a, c, retour);
            if (p == null) vue.afficherAucunResultat("aucun parcours de " + c.getNbDescentes() + " descente(s) depuis "
                    + a + (retour ? " avec retour" : "") + " qui respecte vos critères.");
            else vue.afficherChemin(p);
        } catch (IllegalStateException | IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
        }
    }

    /** Extension : front de Pareto puis choix du compromis selon les poids de l'usager. */
    void compromis() {
        Point a = demanderPoint("Point de départ");
        if (a == null) return;
        Point b = demanderPoint("Point d'arrivée");
        if (b == null) return;
        try {
            List<Itineraire> front = multi.frontPareto(domaine, a, b, Filtre.depuis(session.getCriteres()));
            if (front.isEmpty()) {
                vue.afficherAucunResultat("aucun itinéraire de " + a + " à " + b + " avec vos critères.");
                return;
            }
            vue.afficherFrontPareto(front);
            if (front.size() == 1) {
                vue.afficherMessage("Un seul itinéraire est le meilleur sur tous les critères.");
                vue.afficherChemin(front.get(0));
                return;
            }
            vue.afficherMessage("Donnez l'importance de chaque critère (0 = sans importance, 10 = très important).");
            while (true) {
                int pd = vue.saisirEntier("Importance de la durée", 0, 10);
                int pl = vue.saisirEntier("Importance d'une descente courte", 0, 10);
                int pr = vue.saisirEntier("Importance de prendre peu de remontées", 0, 10);
                try {
                    Itineraire it = multi.compromis(front, pd, pl, pr);
                    vue.afficherMessage("Meilleur compromis pour vos poids : n° " + (front.indexOf(it) + 1));
                    vue.afficherChemin(it);
                    return;
                } catch (IllegalArgumentException e) {
                    vue.afficherErreur(e.getMessage());
                }
            }
        } catch (IllegalStateException | IllegalArgumentException e) {
            vue.afficherErreur(e.getMessage());
        }
    }
}
