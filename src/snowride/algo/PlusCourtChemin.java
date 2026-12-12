package snowride.algo;

import snowride.modele.*;

import java.util.*;

/**
 * Recherche d'itinéraire par l'algorithme de Dijkstra.
 * <p>
 * Source : cours de théorie des graphes ING2 (J. Palasi) et Cormen et al.,
 * Introduction to Algorithms, chapitre 24.3.
 * <p>
 * Tous les poids sont positifs ou nuls, donc Dijkstra est exact. Le même code sert aux trois
 * critères : seule la fonction de poids change. En cas d'égalité sur le critère principal,
 * on garde le chemin le plus rapide (comparaison lexicographique du couple (critère, durée)).
 * <p>
 * Complexité avec listes d'adjacence et file de priorité (tas binaire) : O((V + A) log V).
 */
public class PlusCourtChemin {
    private final Domaine domaine;

    public PlusCourtChemin(Domaine domaine) {
        this.domaine = domaine;
    }

    /** Élément de la file de priorité : un point avec son coût (principal, secondaire). */
    private static class Noeud {
        final Point point;
        final double cout;
        final double duree;

        Noeud(Point point, double cout, double duree) {
            this.point = point;
            this.cout = cout;
            this.duree = duree;
        }
    }

    private static final double EPS = 1e-9;

    /** @return vrai si (c1, d1) est strictement meilleur que (c2, d2) */
    private static boolean meilleur(double c1, double d1, double c2, double d2) {
        if (c1 < c2 - EPS) return true;
        if (c1 > c2 + EPS) return false;
        return d1 < d2 - EPS;
    }

    /**
     * Cherche le meilleur itinéraire entre deux points.
     *
     * @param depart      point de départ
     * @param arrivee     point d'arrivée
     * @param critere     critère à minimiser
     * @param contraintes segments autorisés (seuls les segments ouverts sont utilisés)
     * @return le chemin trouvé, un chemin vide si depart == arrivee, ou null si aucun chemin n'existe
     */
    public Chemin rechercher(Point depart, Point arrivee, Critere critere, Contraintes contraintes) {
        Map<Niveau, Double> vitesses = domaine.getVitesses();
        Map<Point, Double> cout = new HashMap<>();
        Map<Point, Double> duree = new HashMap<>();
        Map<Point, Segment> precedent = new HashMap<>();
        Set<Point> traites = new HashSet<>();
        PriorityQueue<Noeud> file = new PriorityQueue<>((a, b) -> {
            if (Math.abs(a.cout - b.cout) > EPS) return Double.compare(a.cout, b.cout);
            return Double.compare(a.duree, b.duree);
        });

        cout.put(depart, 0.0);
        duree.put(depart, 0.0);
        file.add(new Noeud(depart, 0, 0));

        while (!file.isEmpty()) {
            Noeud n = file.poll();
            if (traites.contains(n.point)) continue;   // entrée périmée de la file
            traites.add(n.point);
            if (n.point == arrivee) break;
            for (Segment s : domaine.getSortants(n.point)) {
                if (!contraintes.autorise(s)) continue;
                Point v = s.getExtremite();
                if (traites.contains(v)) continue;
                double c = n.cout + critere.poids(s, vitesses);
                double d = n.duree + s.duree(vitesses);
                if (!cout.containsKey(v) || meilleur(c, d, cout.get(v), duree.get(v))) {
                    cout.put(v, c);
                    duree.put(v, d);
                    precedent.put(v, s);
                    file.add(new Noeud(v, c, d));
                }
            }
        }

        if (!traites.contains(arrivee)) return null;
        // reconstruction du chemin en remontant les prédécesseurs
        LinkedList<Segment> liste = new LinkedList<>();
        Point p = arrivee;
        while (p != depart) {
            Segment s = precedent.get(p);
            liste.addFirst(s);
            p = s.getOrigine();
        }
        Chemin chemin = new Chemin(depart, vitesses);
        for (Segment s : liste) chemin.ajouter(s);
        return chemin;
    }

    /** Recherche sans contrainte particulière (tous les segments ouverts). */
    public Chemin rechercher(Point depart, Point arrivee, Critere critere) {
        return rechercher(depart, arrivee, critere, new Contraintes());
    }
}
