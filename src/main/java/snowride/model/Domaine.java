package snowride.model;

import java.util.*;

/**
 * Graphe orienté du domaine, représenté par listes d'adjacence :
 * pour chaque point, la liste des segments qui en partent (sortants)
 * et celle des segments qui y arrivent (entrants).
 * Un seul objet Domaine est partagé par toutes les sessions.
 */
public class Domaine {
    private final String nom;
    private final List<Point> points = new ArrayList<>();
    private final List<Segment> segments = new ArrayList<>();
    private final Map<String, Point> pointsParId = new HashMap<>();
    private final Map<String, Segment> segmentsParId = new HashMap<>();
    private final List<List<Segment>> sortants = new ArrayList<>();
    private final List<List<Segment>> entrants = new ArrayList<>();

    public Domaine(String nom) { this.nom = nom; }

    /** Ajoute un point et lui donne son index. */
    public void ajouterPoint(Point p) {
        p.setIndex(points.size());
        points.add(p);
        pointsParId.put(p.getId(), p);
        sortants.add(new ArrayList<>());
        entrants.add(new ArrayList<>());
    }

    /** Ajoute un segment entre deux points déjà présents. */
    public void ajouterSegment(Segment s) {
        s.setIndex(segments.size());
        segments.add(s);
        segmentsParId.put(s.getId(), s);
        sortants.get(s.getOrigine().getIndex()).add(s);
        entrants.get(s.getExtremite().getIndex()).add(s);
    }

    public List<Segment> sortants(Point p) { return Collections.unmodifiableList(sortants.get(p.getIndex())); }
    public List<Segment> entrants(Point p) { return Collections.unmodifiableList(entrants.get(p.getIndex())); }

    public List<Point> pointsAcces() {
        List<Point> r = new ArrayList<>();
        for (Point p : points) if (p.estAcces()) r.add(p);
        return r;
    }

    public Point trouverPoint(String id) { return pointsParId.get(id); }
    public Segment trouverSegment(String id) { return segmentsParId.get(id); }
    public List<Point> getPoints() { return Collections.unmodifiableList(points); }
    public List<Segment> getSegments() { return Collections.unmodifiableList(segments); }
    public int nbPoints() { return points.size(); }
    public String getNom() { return nom; }
}
