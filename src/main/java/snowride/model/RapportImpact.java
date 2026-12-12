package snowride.model;

import java.util.*;

/** Résultat d'une analyse d'accessibilité ou de l'impact d'une fermeture. Ne modifie pas le domaine. */
public class RapportImpact {
    private final Set<Point> pointsInaccessibles;
    private final Set<Point> pointsSansRetour;
    private final Set<Segment> segmentsInutilisables;
    private final List<Zone> zones;

    public RapportImpact(Set<Point> pointsInaccessibles, Set<Point> pointsSansRetour,
                         Set<Segment> segmentsInutilisables, List<Zone> zones) {
        this.pointsInaccessibles = pointsInaccessibles;
        this.pointsSansRetour = pointsSansRetour;
        this.segmentsInutilisables = segmentsInutilisables;
        this.zones = zones;
    }

    public Set<Point> getPointsInaccessibles() { return pointsInaccessibles; }
    public Set<Point> getPointsSansRetour() { return pointsSansRetour; }
    public Set<Segment> getSegmentsInutilisables() { return segmentsInutilisables; }
    public List<Zone> getZones() { return zones; }
}
