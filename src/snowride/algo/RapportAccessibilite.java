package snowride.algo;

import snowride.modele.Point;

import java.util.*;

// resultat de Accessibilite, les points sont toujours rendus dans l'ordre de points.txt
public class RapportAccessibilite {
    private final Set<Point> atteignables;
    private final Set<Point> retourPossible;
    private final Set<Point> tous;   // sert juste a garder l'ordre du fichier

    public RapportAccessibilite(Set<Point> atteignables, Set<Point> retourPossible, Collection<Point> tous) {
        this.atteignables = atteignables;
        this.retourPossible = retourPossible;
        this.tous = new LinkedHashSet<>(tous);
    }

    public Set<Point> getAtteignables() { return trie(atteignables); }

    public Set<Point> getRetourPossible() { return trie(retourPossible); }

    // on peut y aller et en revenir
    public Set<Point> getAccessibles() {
        Set<Point> res = new LinkedHashSet<>();
        for (Point p : tous) if (atteignables.contains(p) && retourPossible.contains(p)) res.add(p);
        return res;
    }

    // on peut y aller mais on reste coince
    public Set<Point> getSansRetour() {
        Set<Point> res = new LinkedHashSet<>();
        for (Point p : tous) if (atteignables.contains(p) && !retourPossible.contains(p)) res.add(p);
        return res;
    }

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
