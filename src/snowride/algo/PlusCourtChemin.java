package snowride.algo;

import snowride.modele.*;

import java.util.*;

// Dijkstra, meme code pour les 3 criteres (seul le poids change), a egalite on prend le plus rapide
public class PlusCourtChemin {
    private final Domaine domaine;

    public PlusCourtChemin(Domaine domaine) {
        this.domaine = domaine;
    }

    // element de la file : le point, son cout et sa duree (pour departager)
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

    // tolerance pour comparer des doubles
    private static final double EPS = 1e-9;

    // plus petit cout d'abord, puis plus petite duree
    private static class ComparateurNoeuds implements Comparator<Noeud> {
        @Override
        public int compare(Noeud a, Noeud b) {
            if (Math.abs(a.cout - b.cout) > EPS) return Double.compare(a.cout, b.cout);
            return Double.compare(a.duree, b.duree);
        }
    }

    // vrai si (c1, d1) est strictement mieux que (c2, d2)
    private static boolean meilleur(double c1, double d1, double c2, double d2) {
        if (c1 < c2 - EPS) return true;
        if (c1 > c2 + EPS) return false;
        return d1 < d2 - EPS;
    }

    // renvoie un chemin vide si depart == arrivee, et null si on peut pas y aller
    public Chemin rechercher(Point depart, Point arrivee, Critere critere, Contraintes contraintes) {
        Map<Niveau, Double> vitesses = domaine.getVitesses();
        Map<Point, Double> cout = new HashMap<>();          // meilleur cout connu
        Map<Point, Double> duree = new HashMap<>();         // duree qui va avec
        Map<Point, Segment> precedent = new HashMap<>();    // pour reconstruire le chemin
        Set<Point> traites = new HashSet<>();               // cout definitif
        PriorityQueue<Noeud> file = new PriorityQueue<>(new ComparateurNoeuds());

        cout.put(depart, 0.0);
        duree.put(depart, 0.0);
        file.add(new Noeud(depart, 0, 0));

        while (!file.isEmpty()) {
            Noeud n = file.poll();
            // un point peut etre plusieurs fois dans la file, seule la 1ere sortie compte
            if (traites.contains(n.point)) continue;
            traites.add(n.point);
            if (n.point == arrivee) break;
            for (Segment s : domaine.getSortants(n.point)) {
                if (!contraintes.autorise(s)) continue;
                Point v = s.getExtremite();
                if (traites.contains(v)) continue;
                double c = n.cout + critere.poids(s, vitesses);
                double d = n.duree + s.duree(vitesses);
                // relachement : on garde si c'est mieux que ce qu'on avait
                if (!cout.containsKey(v) || meilleur(c, d, cout.get(v), duree.get(v))) {
                    cout.put(v, c);
                    duree.put(v, d);
                    precedent.put(v, s);
                    file.add(new Noeud(v, c, d));
                }
            }
        }

        if (!traites.contains(arrivee)) return null;
        // on remonte depuis l'arrivee jusqu'au depart avec les precedents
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

    public Chemin rechercher(Point depart, Point arrivee, Critere critere) {
        return rechercher(depart, arrivee, critere, new Contraintes());
    }
}
