package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Accessibilité du domaine par deux parcours en largeur (BFS) depuis les points d'accès :
 * l'un suit les segments sortants (peut-on y aller ?), l'autre les entrants (peut-on en revenir ?).
 * Complexité : O(n + m) par BFS avec les listes d'adjacence.
 */
public class Accessibilite {

    /** Points que l'on peut atteindre depuis un point d'accès. */
    public Set<Point> atteignables(Domaine d, Filtre f) { return bfs(d, f, false); }

    /** Points depuis lesquels on peut revenir à un point d'accès. */
    public Set<Point> reviennent(Domaine d, Filtre f) { return bfs(d, f, true); }

    /** État du domaine avec ce filtre : points inaccessibles, sans retour, segments inutilisables, zones. */
    public RapportImpact analyser(Domaine d, Filtre f) {
        Set<Point> att = atteignables(d, f), rev = reviennent(d, f);
        Set<Point> inacc = new LinkedHashSet<>(), sansRetour = new LinkedHashSet<>();
        for (Point p : d.getPoints()) {
            if (!att.contains(p)) inacc.add(p);
            else if (!rev.contains(p)) sansRetour.add(p);
        }
        Set<Segment> inutil = new LinkedHashSet<>();
        for (Segment s : d.getSegments())
            if (f.accepte(s) && !(att.contains(s.getOrigine()) && rev.contains(s.getExtremite()))) inutil.add(s);
        return new RapportImpact(inacc, sansRetour, inutil, zones(d, f));
    }

    /**
     * Impact de la fermeture d'un segment : ce qui devient inaccessible, sans retour ou inutilisable
     * par rapport à l'état actuel. Le domaine n'est pas modifié.
     */
    public RapportImpact impactFermeture(Domaine d, Segment ferme) {
        RapportImpact avant = analyser(d, new Filtre());
        RapportImpact apres = analyser(d, new Filtre().simulerFermeture(ferme));
        Set<Point> inacc = difference(apres.getPointsInaccessibles(), avant.getPointsInaccessibles());
        Set<Point> sansRetour = difference(apres.getPointsSansRetour(), avant.getPointsSansRetour());
        Set<Segment> inutil = new LinkedHashSet<>();
        for (Segment s : d.getSegments()) {
            if (s == ferme || !s.estOuvert()) continue;
            boolean utilAvant = !avant.getSegmentsInutilisables().contains(s);
            if (utilAvant && (inacc.contains(s.getOrigine()) || apres.getSegmentsInutilisables().contains(s)))
                inutil.add(s);
        }
        return new RapportImpact(inacc, sansRetour, inutil, apres.getZones());
    }

    private Set<Point> bfs(Domaine d, Filtre f, boolean inverse) {
        Set<Point> vus = new LinkedHashSet<>(d.pointsAcces());
        Deque<Point> file = new ArrayDeque<>(vus);
        while (!file.isEmpty()) {
            Point u = file.poll();
            for (Segment s : inverse ? d.entrants(u) : d.sortants(u)) {
                if (!f.accepte(s)) continue;
                Point v = inverse ? s.getOrigine() : s.getExtremite();
                if (vus.add(v)) file.add(v);
            }
        }
        return vus;
    }

    /** Groupes de points reliés en ignorant le sens des segments (BFS sur sortants et entrants). */
    private List<Zone> zones(Domaine d, Filtre f) {
        List<Zone> zones = new ArrayList<>();
        Set<Point> vus = new HashSet<>();
        for (Point depart : d.getPoints()) {
            if (vus.contains(depart)) continue;
            Set<Point> z = new LinkedHashSet<>();
            Deque<Point> file = new ArrayDeque<>();
            file.add(depart); vus.add(depart); z.add(depart);
            while (!file.isEmpty()) {
                Point u = file.poll();
                List<Segment> voisins = new ArrayList<>(d.sortants(u));
                voisins.addAll(d.entrants(u));
                for (Segment s : voisins) {
                    if (!f.accepte(s)) continue;
                    Point v = s.getOrigine() == u ? s.getExtremite() : s.getOrigine();
                    if (vus.add(v)) { z.add(v); file.add(v); }
                }
            }
            zones.add(new Zone(z));
        }
        return zones;
    }

    private static <T> Set<T> difference(Set<T> a, Set<T> b) {
        Set<T> r = new LinkedHashSet<>(a);
        r.removeAll(b);
        return r;
    }
}
