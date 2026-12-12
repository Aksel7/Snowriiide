package snowride.modele;

// un arc du graphe (piste ou remontee), toujours dans un seul sens
public abstract class Segment {
    private final String id;
    private final String nom;
    private final Point origine;
    private final Point extremite;
    private Etat etat;   // peut changer pendant l'execution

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

    // temps de parcours en minutes, chaque sous-classe le calcule a sa facon
    public abstract double duree(java.util.Map<Niveau, Double> vitesses);

    // distance skiee en metres (0 pour une remontee)
    public abstract double longueur();

    public abstract boolean estRemontee();

    public abstract String description();

    @Override
    public String toString() { return id + " " + nom; }
}
