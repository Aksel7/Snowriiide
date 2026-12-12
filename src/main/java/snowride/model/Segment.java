package snowride.model;

/**
 * Arc orienté du graphe : une piste ou une remontée.
 * Les algorithmes ne manipulent que des segments, sans connaître leur type.
 */
public abstract class Segment {
    private final String id;
    private final String nom;
    private final Point origine;
    private final Point extremite;
    private Etat etat;
    private int index = -1;

    protected Segment(String id, String nom, Point origine, Point extremite, Etat etat) {
        this.id = id;
        this.nom = nom;
        this.origine = origine;
        this.extremite = extremite;
        this.etat = etat;
    }

    /** @return durée pour parcourir le segment, en secondes */
    public abstract int duree();

    /** @return longueur comptée pour l'usager, en mètres (0 pour une remontée) */
    public abstract int longueur();

    /** @return 1 pour une remontée, 0 pour une piste */
    public abstract int nbRemontees();

    /** @return vrai si le segment est une piste (une descente) */
    public abstract boolean estPiste();

    public void ouvrir() { etat = Etat.OUVERT; }
    public void fermer() { etat = Etat.FERME; }
    public boolean estOuvert() { return etat == Etat.OUVERT; }

    /** Position du segment dans la liste des segments du domaine (de 0 à m-1). */
    public int getIndex() { return index; }

    void setIndex(int index) { this.index = index; }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public Point getOrigine() { return origine; }
    public Point getExtremite() { return extremite; }
    public Etat getEtat() { return etat; }

    @Override
    public String toString() { return id + " " + nom; }
}
