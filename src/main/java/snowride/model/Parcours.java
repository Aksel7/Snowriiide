package snowride.model;

import java.util.List;

/** Parcours de glisse : un nombre de descentes, avec ou sans retour au départ. */
public class Parcours extends Chemin {
    private final boolean retourDepart;

    public Parcours(Point depart, Point arrivee, List<Segment> segments, boolean retourDepart) {
        super(depart, arrivee, segments);
        this.retourDepart = retourDepart;
    }

    public boolean isRetourDepart() { return retourDepart; }
}
