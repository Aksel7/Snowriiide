package snowride.modele;

/**
 * Arc du graphe orienté : une piste ou une remontée entre deux points.
 */
public abstract class Segment {
    private final String id;
    private final String nom;
    private final Point origine;
    private final Point extremite;
    private Etat etat;

    protected Segment(String id, String nom, Point origine, Point extremite, Etat etat) {
        this.id = id;
        this.nom = nom;
        this.origine = origine;
        this.extremite = extremite;
        this.etat = etat;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public Point getOrigine() { return origine; }
    public Point getExtremite() { return extremite; }
    public Etat getEtat() { return etat; }
    public boolean estOuvert() { return etat == Etat.OUVERT; }
    public void ouvrir() { etat = Etat.OUVERT; }
    public void fermer() { etat = Etat.FERME; }
    public void setEtat(Etat etat) { this.etat = etat; }

    /** @param vitesses vitesses du domaine (m/min) par niveau, utilisées par les pistes */
    public abstract double duree(java.util.Map<Niveau, Double> vitesses);

    /** @return longueur en mètres (0 pour une remontée, on ne compte que la glisse) */
    public abstract double longueur();

    /** @return vrai pour une remontée */
    public abstract boolean estRemontee();

    /** @return description courte pour l'affichage */
    public abstract String description();

    @Override
    public String toString() { return id + " " + nom; }
}
