package snowride.model;

import java.util.List;

/** Parcours de glisse : un nombre de descentes, avec ou sans retour au départ. */
public class Parcours extends Chemin {
    private final boolean retourDepart;
    private final int nbDescentes;

    public Parcours(Point depart, Point arrivee, List<Segment> segments, boolean retourDepart) {
        super(depart, arrivee, segments);
        this.retourDepart = retourDepart;
        int n = 0;
        for (Segment s : segments) if (s.estPiste()) n++;
        this.nbDescentes = n;
    }

    public boolean isRetourDepart() { return retourDepart; }
    public int getNbDescentes() { return nbDescentes; }
}
