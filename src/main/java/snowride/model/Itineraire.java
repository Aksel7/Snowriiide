package snowride.model;

import java.util.List;

/** Chemin entre deux points choisis par l'usager. */
public class Itineraire extends Chemin {
    public Itineraire(Point depart, Point arrivee, List<Segment> segments) {
        super(depart, arrivee, segments);
    }
}
