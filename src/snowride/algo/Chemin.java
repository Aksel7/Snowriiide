package snowride.algo;

import snowride.modele.*;

import java.util.*;

/**
 * Liste ordonnée de segments qui se suivent (l'arrivée de l'un est le départ du suivant).
 * Sert à la fois pour les itinéraires et pour les parcours de glisse.
 */
public class Chemin {
    private final Point depart;
    private final List<Segment> segments = new ArrayList<>();
    private final Map<Niveau, Double> vitesses;

    /**
     * @param depart   point de départ
     * @param vitesses vitesses du domaine (pour calculer la durée des pistes)
     */
    public Chemin(Point depart, Map<Niveau, Double> vitesses) {
        this.depart = depart;
        this.vitesses = vitesses;
    }

    /**
     * Ajoute un segment à la fin du chemin.
     * @throws IllegalArgumentException si le segment ne part pas de la fin actuelle du chemin
     */
    public void ajouter(Segment s) {
        if (s.getOrigine() != getArrivee())
            throw new IllegalArgumentException("Le segment " + s.getId() + " ne part pas de "
                    + getArrivee().getId());
        segments.add(s);
    }

    public Point getDepart() { return depart; }

    /** @return le dernier point du chemin (le départ si le chemin est vide) */
    public Point getArrivee() {
        return segments.isEmpty() ? depart : segments.get(segments.size() - 1).getExtremite();
    }

    public List<Segment> getSegments() { return Collections.unmodifiableList(segments); }
    public boolean estVide() { return segments.isEmpty(); }

    /** @return durée totale en minutes */
    public double duree() {
        double d = 0;
        for (Segment s : segments) d += s.duree(vitesses);
        return d;
    }

    /** @return distance totale à ski en mètres */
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

    /** @return la durée d'un segment avec les vitesses du domaine */
    public double dureeSegment(Segment s) { return s.duree(vitesses); }

    /** @return les identifiants des segments, ex. "S1, S3" */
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
