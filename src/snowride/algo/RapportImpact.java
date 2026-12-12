package snowride.algo;

import snowride.modele.Point;
import snowride.modele.Segment;

import java.util.*;

// ce que change la fermeture d'un segment (accessibilite avant / apres)
public class RapportImpact {
    private final Segment segment;
    private final RapportAccessibilite avant;
    private final RapportAccessibilite apres;

    public RapportImpact(Segment segment, RapportAccessibilite avant, RapportAccessibilite apres) {
        this.segment = segment;
        this.avant = avant;
        this.apres = apres;
    }

    public Segment getSegment() { return segment; }
    public RapportAccessibilite getAvant() { return avant; }
    public RapportAccessibilite getApres() { return apres; }

    // accessibles avant mais plus apres
    public Set<Point> getPointsPerdus() {
        Set<Point> res = new LinkedHashSet<>(avant.getAccessibles());
        res.removeAll(apres.getAccessibles());
        return res;
    }
}
