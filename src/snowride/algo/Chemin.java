package snowride.algo;

import snowride.modele.*;

import java.util.*;

// suite de segments bout a bout, sert pour les itineraires et pour les boucles
public class Chemin {
    private final Point depart;
    private final List<Segment> segments = new ArrayList<>();
    // les vitesses du domaine pour calculer la duree des pistes
    private final Map<Niveau, Double> vitesses;

    public Chemin(Point depart, Map<Niveau, Double> vitesses) {
        this.depart = depart;
        this.vitesses = vitesses;
    }

    // le segment doit partir de la ou le chemin s'arrete
    public void ajouter(Segment s) {
        if (s.getOrigine() != getArrivee())
            throw new IllegalArgumentException("Le segment " + s.getId() + " ne part pas de "
                    + getArrivee().getId());
        segments.add(s);
    }

    public Point getDepart() { return depart; }

    // si le chemin est vide on est toujours au depart
    public Point getArrivee() {
        return segments.isEmpty() ? depart : segments.get(segments.size() - 1).getExtremite();
    }

    public List<Segment> getSegments() { return Collections.unmodifiableList(segments); }
    public boolean estVide() { return segments.isEmpty(); }

    // en minutes, attente des remontees comprise
    public double duree() {
        double d = 0;
        for (Segment s : segments) d += s.duree(vitesses);
        return d;
    }

    // en metres, les remontees comptent pour 0
    public double longueur() {
        double l = 0;
        for (Segment s : segments) l += s.longueur();
        return l;
    }

    public int nbDescentes() {
        int n = 0;
        for (Segment s : segments) if (!s.estRemontee()) n++;
        return n;
    }

    public int nbRemontees() { return segments.size() - nbDescentes(); }

    public double dureeSegment(Segment s) { return s.duree(vitesses); }

    // ex : "S1, S3"
    public String identifiants() {
        StringBuilder sb = new StringBuilder();
        for (Segment s : segments) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(s.getId());
        }
        return sb.toString();
    }

    @Override
    public String toString() { return "[" + identifiants() + "]"; }
}
