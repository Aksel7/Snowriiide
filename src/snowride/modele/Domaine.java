package snowride.modele;

import snowride.exceptions.DonneesIncoherentesException;
import snowride.exceptions.SaisieInvalideException;

import java.util.*;

// le graphe du domaine : les points sont les sommets, les pistes/remontees sont les arcs (orientes)
public class Domaine {
    private final String nom;
    private final Map<Niveau, Double> vitesses = new EnumMap<>(Niveau.class);
    // LinkedHashMap pour garder l'ordre du fichier a l'affichage
    private final Map<String, Point> points = new LinkedHashMap<>();
    private final Map<String, Segment> segments = new LinkedHashMap<>();
    // listes d'adjacence : ce qui part et ce qui arrive sur chaque point
    private final Map<Point, List<Segment>> sortants = new HashMap<>();
    private final Map<Point, List<Segment>> entrants = new HashMap<>();
    private final List<String> avertissements = new ArrayList<>();

    public Domaine(String nom) {
        this.nom = nom;
        // vitesses par defaut en m/min, domaine.txt peut les remplacer
        vitesses.put(Niveau.VERTE, 200.0);
        vitesses.put(Niveau.BLEUE, 300.0);
        vitesses.put(Niveau.ROUGE, 400.0);
        vitesses.put(Niveau.NOIRE, 500.0);
    }

    public String getNom() { return nom; }

    public Map<Niveau, Double> getVitesses() { return vitesses; }

    public void setVitesse(Niveau niveau, double vitesse) { vitesses.put(niveau, vitesse); }

    public void ajouterPoint(Point p) throws DonneesIncoherentesException {
        if (points.containsKey(p.getId()))
            throw new DonneesIncoherentesException("Identifiant de point dupliqué : " + p.getId());
        points.put(p.getId(), p);
        sortants.put(p, new ArrayList<>());
        entrants.put(p, new ArrayList<>());
    }

    // les deux points du segment doivent deja etre dans le domaine
    public void ajouterSegment(Segment s) throws DonneesIncoherentesException {
        if (segments.containsKey(s.getId()))
            throw new DonneesIncoherentesException("Identifiant de segment dupliqué : " + s.getId());
        if (!points.containsValue(s.getOrigine()) || !points.containsValue(s.getExtremite()))
            throw new DonneesIncoherentesException("Le segment " + s.getId() + " relie un point inconnu");
        segments.put(s.getId(), s);
        sortants.get(s.getOrigine()).add(s);
        entrants.get(s.getExtremite()).add(s);
    }

    // on essaie en majuscules d'abord (p1 -> P1) puis tel quel
    public Point trouverPoint(String id) throws SaisieInvalideException {
        Point p = points.get(id == null ? "" : id.trim().toUpperCase());
        if (p == null) p = points.get(id == null ? "" : id.trim());
        if (p == null) throw new SaisieInvalideException("Point inconnu : " + id);
        return p;
    }

    public Segment trouverSegment(String id) throws SaisieInvalideException {
        Segment s = segments.get(id == null ? "" : id.trim().toUpperCase());
        if (s == null) s = segments.get(id == null ? "" : id.trim());
        if (s == null) throw new SaisieInvalideException("Segment inconnu : " + id);
        return s;
    }

    // version sans exception utilisee au chargement, renvoie null si absent
    public Point getPoint(String id) { return points.get(id); }

    // en lecture seule, on ne modifie le graphe que via les methodes ajouter
    public Collection<Point> getPoints() { return Collections.unmodifiableCollection(points.values()); }
    public Collection<Segment> getSegments() { return Collections.unmodifiableCollection(segments.values()); }

    public List<Segment> getSortants(Point p) { return Collections.unmodifiableList(sortants.get(p)); }
    public List<Segment> getEntrants(Point p) { return Collections.unmodifiableList(entrants.get(p)); }

    public List<Point> getPointsAcces() {
        List<Point> res = new ArrayList<>();
        for (Point p : points.values()) if (p.estAcces()) res.add(p);
        return res;
    }

    public List<Piste> getPistes() {
        List<Piste> res = new ArrayList<>();
        for (Segment s : segments.values()) if (s instanceof Piste) res.add((Piste) s);
        return res;
    }

    public List<Remontee> getRemontees() {
        List<Remontee> res = new ArrayList<>();
        for (Segment s : segments.values()) if (s instanceof Remontee) res.add((Remontee) s);
        return res;
    }

    public void ajouterAvertissement(String message) { avertissements.add(message); }
    public List<String> getAvertissements() { return Collections.unmodifiableList(avertissements); }

    public int nbPoints() { return points.size(); }
}
