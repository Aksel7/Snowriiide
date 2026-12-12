package snowride.algo;

import snowride.modele.Point;

import java.util.*;

/**
 * Résultat d'une analyse d'accessibilité. Un point est accessible si on peut l'atteindre
 * depuis un point d'accès ET revenir ensuite à un point d'accès.
 */
public class RapportAccessibilite {
    private final Set<Point> atteignables;
    private final Set<Point> retourPossible;
    private final Set<Point> tous;

    public RapportAccessibilite(Set<Point> atteignables, Set<Point> retourPossible, Collection<Point> tous) {
        this.atteignables = atteignables;
        this.retourPossible = retourPossible;
        this.tous = new LinkedHashSet<>(tous);
    }

    /** @return points qu'on peut atteindre depuis un point d'accès */
    public Set<Point> getAtteignables() { return trie(atteignables); }

    /** @return points depuis lesquels on peut revenir à un point d'accès */
    public Set<Point> getRetourPossible() { return trie(retourPossible); }

    /** @return points atteignables ET d'où l'on peut revenir */
    public Set<Point> getAccessibles() {
        Set<Point> res = new LinkedHashSet<>();
        for (Point p : tous) if (atteignables.contains(p) && retourPossible.contains(p)) res.add(p);
        return res;
    }

    /** @return points atteignables mais d'où l'on ne peut pas revenir */
    public Set<Point> getSansRetour() {
        Set<Point> res = new LinkedHashSet<>();
        for (Point p : tous) if (atteignables.contains(p) && !retourPossible.contains(p)) res.add(p);
        return res;
    }

    /** @return points qu'on ne peut pas atteindre */
    public Set<Point> getInatteignables() {
        Set<Point> res = new LinkedHashSet<>();
        for (Point p : tous) if (!atteignables.contains(p)) res.add(p);
        return res;
    }

    private Set<Point> trie(Set<Point> ens) {
        Set<Point> res = new LinkedHashSet<>();
        for (Point p : tous) if (ens.contains(p)) res.add(p);
        return res;
    }
}
