package snowride.algo;

import snowride.modele.*;

import java.util.*;

/**
 * Étude de l'accessibilité du domaine par parcours en largeur (BFS).
 * <p>
 * Source : cours de théorie des graphes ING2 et Cormen et al., chapitre 22.2.
 * <p>
 * Un BFS direct depuis les points d'accès (en suivant les segments sortants) répond à
 * « peut-on y aller ? ». Un BFS inverse (en suivant les segments entrants à l'envers)
 * répond à « peut-on en revenir ? ». Un point est accessible s'il est dans les deux ensembles.
 * Complexité : O(V + A) avec les listes d'adjacence.
 */
public class Accessibilite {
    private final Domaine domaine;

    public Accessibilite(Domaine domaine) {
        this.domaine = domaine;
    }

    /** Analyse l'accessibilité avec l'état actuel du domaine. */
    public RapportAccessibilite analyser() {
        Set<Point> atteignables = bfs(true);
        Set<Point> retour = bfs(false);
        return new RapportAccessibilite(atteignables, retour, domaine.getPoints());
    }

    /**
     * Étudie l'impact de la fermeture d'un segment SANS modifier le domaine :
     * le segment est fermé le temps du calcul puis remis dans son état d'origine.
     */
    public RapportImpact simulerFermeture(Segment s) {
        RapportAccessibilite avant = analyser();
        Etat etatInitial = s.getEtat();
        s.fermer();
        RapportAccessibilite apres;
        try {
            apres = analyser();
        } finally {
            s.setEtat(etatInitial);
        }
        return new RapportImpact(s, avant, apres);
    }

    /**
     * Parcours en largeur multi-sources depuis les points d'accès.
     * @param direct vrai : on suit les segments sortants ; faux : on remonte les segments entrants
     */
    private Set<Point> bfs(boolean direct) {
        Set<Point> vus = new HashSet<>();
        Deque<Point> file = new ArrayDeque<>();
        for (Point p : domaine.getPointsAcces()) {
            vus.add(p);
            file.add(p);
        }
        while (!file.isEmpty()) {
            Point u = file.poll();
            List<Segment> voisins = direct ? domaine.getSortants(u) : domaine.getEntrants(u);
            for (Segment s : voisins) {
                if (!s.estOuvert()) continue;
                Point v = direct ? s.getExtremite() : s.getOrigine();
                if (vus.add(v)) file.add(v);
            }
        }
        return vus;
    }
}
