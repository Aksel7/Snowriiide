package snowride.modele;

import snowride.exceptions.DonneesIncoherentesException;
import snowride.exceptions.SaisieInvalideException;

import java.util.*;

/**
 * Domaine skiable représenté par un graphe orienté en listes d'adjacence :
 * les sommets sont les points, les arcs sont les segments (pistes et remontées).
 * Pour chaque point on garde ses segments sortants et ses segments entrants.
 */
public class Domaine {
    private final String nom;
    private final Map<Niveau, Double> vitesses = new EnumMap<>(Niveau.class);
    private final Map<String, Point> points = new LinkedHashMap<>();
    private final Map<String, Segment> segments = new LinkedHashMap<>();
    private final Map<Point, List<Segment>> sortants = new HashMap<>();
    private final Map<Point, List<Segment>> entrants = new HashMap<>();
    private final List<String> avertissements = new ArrayList<>();

    public Domaine(String nom) {
        this.nom = nom;
        vitesses.put(Niveau.VERTE, 200.0);
        vitesses.put(Niveau.BLEUE, 300.0);
        vitesses.put(Niveau.ROUGE, 400.0);
        vitesses.put(Niveau.NOIRE, 500.0);
    }

    public String getNom() { return nom; }

    /** @return vitesses en m/min par niveau */
    public Map<Niveau, Double> getVitesses() { return vitesses; }

    public void setVitesse(Niveau niveau, double vitesse) { vitesses.put(niveau, vitesse); }

    /**
     * Ajoute un point au domaine.
     * @throws DonneesIncoherentesException si un point a déjà cet identifiant
     */
    public void ajouterPoint(Point p) throws DonneesIncoherentesException {
        if (points.containsKey(p.getId()))
            throw new DonneesIncoherentesException("Identifiant de point dupliqué : " + p.getId());
        points.put(p.getId(), p);
        sortants.put(p, new ArrayList<>());
        entrants.put(p, new ArrayList<>());
    }

    /**
     * Ajoute un segment au domaine (ses deux points doivent déjà exister).
     * @throws DonneesIncoherentesException si l'identifiant existe déjà ou si un point est inconnu
     */
    public void ajouterSegment(Segment s) throws DonneesIncoherentesException {
        if (segments.containsKey(s.getId()))
            throw new DonneesIncoherentesException("Identifiant de segment dupliqué : " + s.getId());
        if (!points.containsValue(s.getOrigine()) || !points.containsValue(s.getExtremite()))
            throw new DonneesIncoherentesException("Le segment " + s.getId() + " relie un point inconnu");
        segments.put(s.getId(), s);
        sortants.get(s.getOrigine()).add(s);
        entrants.get(s.getExtremite()).add(s);
    }

    /**
     * @return le point d'identifiant id (insensible à la casse)
     * @throws SaisieInvalideException si aucun point n'a cet identifiant
     */
    public Point trouverPoint(String id) throws SaisieInvalideException {
        Point p = points.get(id == null ? "" : id.trim().toUpperCase());
        if (p == null) p = points.get(id == null ? "" : id.trim());
        if (p == null) throw new SaisieInvalideException("Point inconnu : " + id);
        return p;
    }

    /**
     * @return le segment d'identifiant id (insensible à la casse)
     * @throws SaisieInvalideException si aucun segment n'a cet identifiant
     */
    public Segment trouverSegment(String id) throws SaisieInvalideException {
        Segment s = segments.get(id == null ? "" : id.trim().toUpperCase());
        if (s == null) s = segments.get(id == null ? "" : id.trim());
        if (s == null) throw new SaisieInvalideException("Segment inconnu : " + id);
        return s;
    }

    /** Recherche directe, sans exception (null si absent). Utilisée par le chargeur. */
    public Point getPoint(String id) { return points.get(id); }

    public Collection<Point> getPoints() { return Collections.unmodifiableCollection(points.values()); }
    public Collection<Segment> getSegments() { return Collections.unmodifiableCollection(segments.values()); }

    public List<Segment> getSortants(Point p) { return Collections.unmodifiableList(sortants.get(p)); }
    public List<Segment> getEntrants(Point p) { return Collections.unmodifiableList(entrants.get(p)); }

    /** @return les points d'accès au domaine */
    public List<Point> getPointsAcces() {
        List<Point> res = new ArrayList<>();
        for (Point p : points.values()) if (p.estAcces()) res.add(p);
        return res;
    }

    /** @return les pistes, dans l'ordre du fichier */
    public List<Piste> getPistes() {
        List<Piste> res = new ArrayList<>();
        for (Segment s : segments.values()) if (s instanceof Piste) res.add((Piste) s);
        return res;
    }

    /** @return les remontées, dans l'ordre du fichier */
    public List<Remontee> getRemontees() {
        List<Remontee> res = new ArrayList<>();
        for (Segment s : segments.values()) if (s instanceof Remontee) res.add((Remontee) s);
        return res;
    }

    public void ajouterAvertissement(String message) { avertissements.add(message); }
    public List<String> getAvertissements() { return Collections.unmodifiableList(avertissements); }

    public int nbPoints() { return points.size(); }
}
