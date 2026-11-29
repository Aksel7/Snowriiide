package snowride.model;

import java.util.*;

/** Résultat d'une recherche : une suite d'étapes entre un départ et une arrivée. */
public abstract class Chemin {
    private final Point depart;
    private final Point arrivee;
    private final List<Etape> etapes = new ArrayList<>();

    protected Chemin(Point depart, Point arrivee, List<Segment> segments) {
        this.depart = depart;
        this.arrivee = arrivee;
        int d = 0, l = 0;
        for (Segment s : segments) {
            d += s.duree();
            l += s.longueur();
            etapes.add(new Etape(s, d, l));
        }
    }

    public int dureeTotale() { return etapes.isEmpty() ? 0 : etapes.get(etapes.size() - 1).getDureeCumulee(); }
    public int longueurTotale() { return etapes.isEmpty() ? 0 : etapes.get(etapes.size() - 1).getLongueurCumulee(); }

    public int nbRemontees() {
        int n = 0;
        for (Etape e : etapes) n += e.getSegment().nbRemontees();
        return n;
    }

    public int nbDescentes() {
        int n = 0;
        for (Etape e : etapes) if (e.getSegment().estPiste()) n++;
        return n;
    }

    /** @return les identifiants des segments, dans l'ordre */
    public List<String> ids() {
        List<String> r = new ArrayList<>();
        for (Etape e : etapes) r.add(e.getSegment().getId());
        return r;
    }

    public Point getDepart() { return depart; }
    public Point getArrivee() { return arrivee; }
    public List<Etape> getEtapes() { return Collections.unmodifiableList(etapes); }
}
