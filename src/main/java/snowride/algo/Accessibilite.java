package snowride.algo;

import snowride.model.*;
import java.util.*;

/**
 * Accessibilité du domaine par deux parcours en largeur (BFS) depuis les points d'accès :
 *   - le premier suit les segments sortants : « peut-on y aller ? »
 *   - le second suit les segments entrants : « peut-on en revenir ? »
 * Un point est bien accessible s'il est dans les deux ensembles.
 * Complexité : O(n + m) par BFS avec les listes d'adjacence.
 */
public class Accessibilite {

    /** Points que l'on peut atteindre depuis un point d'accès. */
    public Set<Point> atteignables(Domaine d, Filtre f) {
        return bfs(d, f, false);
    }

    /** Points depuis lesquels on peut revenir à un point d'accès. */
    public Set<Point> reviennent(Domaine d, Filtre f) {
        return bfs(d, f, true);
    }

    /** État du domaine avec ce filtre : points inaccessibles, sans retour, segments inutilisables, zones. */
    public RapportImpact analyser(Domaine d, Filtre f) {
        Set<Point> allers = atteignables(d, f);
        Set<Point> retours = reviennent(d, f);

        Set<Point> inaccessibles = new LinkedHashSet<Point>();
        Set<Point> sansRetour = new LinkedHashSet<Point>();
        for (Point p : d.getPoints()) {
            if (!allers.contains(p)) inaccessibles.add(p);
            else if (!retours.contains(p)) sansRetour.add(p);
        }

        // un segment ouvert est inutilisable si on ne peut pas l'atteindre, ou si on ne peut pas revenir après
        Set<Segment> inutilisables = new LinkedHashSet<Segment>();
        for (Segment s : d.getSegments()) {
            if (!f.accepte(s)) continue;
            boolean utilisable = allers.contains(s.getOrigine()) && retours.contains(s.getExtremite());
            if (!utilisable) inutilisables.add(s);
        }
        return new RapportImpact(inaccessibles, sansRetour, inutilisables, zones(d, f));
    }

    /**
     * Impact de la fermeture d'un segment : ce qui devient inaccessible, sans retour ou inutilisable
     * par rapport à l'état actuel. Le domaine n'est pas modifié : on compare deux analyses,
     * l'une avec l'état actuel, l'autre en simulant la fermeture.
     */
    public RapportImpact impactFermeture(Domaine d, Segment ferme) {
        RapportImpact avant = analyser(d, new Filtre());
        RapportImpact apres = analyser(d, new Filtre().simulerFermeture(ferme));

        Set<Point> inaccessibles = differencePoints(apres.getPointsInaccessibles(), avant.getPointsInaccessibles());
        Set<Point> sansRetour = differencePoints(apres.getPointsSansRetour(), avant.getPointsSansRetour());

        Set<Segment> inutilisables = new LinkedHashSet<Segment>();
        for (Segment s : d.getSegments()) {
            if (s == ferme || !s.estOuvert()) continue;
            boolean utilisableAvant = !avant.getSegmentsInutilisables().contains(s);
            boolean devenuInutilisable = inaccessibles.contains(s.getOrigine())
                    || apres.getSegmentsInutilisables().contains(s);
            if (utilisableAvant && devenuInutilisable) inutilisables.add(s);
        }
        return new RapportImpact(inaccessibles, sansRetour, inutilisables, apres.getZones());
    }

    /**
     * Parcours en largeur depuis tous les points d'accès.
     * @param inverse faux : on suit les segments sortants ; vrai : on suit les segments entrants à l'envers
     */
    private Set<Point> bfs(Domaine d, Filtre f, boolean inverse) {
        Set<Point> vus = new LinkedHashSet<Point>(d.pointsAcces());
        Queue<Point> file = new LinkedList<Point>(vus);
        while (!file.isEmpty()) {
            Point u = file.poll();
            List<Segment> segments;
            if (inverse) segments = d.entrants(u);
            else segments = d.sortants(u);

            for (Segment s : segments) {
                if (!f.accepte(s)) continue;
                Point v;
                if (inverse) v = s.getOrigine();
                else v = s.getExtremite();
                if (!vus.contains(v)) {
                    vus.add(v);
                    file.add(v);
                }
            }
        }
        return vus;
    }

    /** Groupes de points reliés en ignorant le sens des segments (BFS sur sortants et entrants). */
    private List<Zone> zones(Domaine d, Filtre f) {
        List<Zone> zones = new ArrayList<Zone>();
        Set<Point> vus = new HashSet<Point>();
        for (Point depart : d.getPoints()) {
            if (vus.contains(depart)) continue;

            Set<Point> zone = new LinkedHashSet<Point>();
            Queue<Point> file = new LinkedList<Point>();
            file.add(depart);
            vus.add(depart);
            zone.add(depart);
            while (!file.isEmpty()) {
                Point u = file.poll();
                List<Segment> voisins = new ArrayList<Segment>(d.sortants(u));
                voisins.addAll(d.entrants(u));
                for (Segment s : voisins) {
                    if (!f.accepte(s)) continue;
                    Point v = s.getExtremite();
                    if (v == u) v = s.getOrigine();
                    if (!vus.contains(v)) {
                        vus.add(v);
                        zone.add(v);
                        file.add(v);
                    }
                }
            }
            zones.add(new Zone(zone));
        }
        return zones;
    }

    /** Points qui sont dans a mais pas dans b. */
    private static Set<Point> differencePoints(Set<Point> a, Set<Point> b) {
        Set<Point> resultat = new LinkedHashSet<Point>();
        for (Point p : a) {
            if (!b.contains(p)) resultat.add(p);
        }
        return resultat;
    }
}
