package snowride.model;

/** Sommet du graphe : un lieu du domaine (gare, croisement, bâtiment...). */
public class Point {
    private final String id;
    private final String nom;
    private final int altitude;
    private final boolean acces;
    private int index = -1;

    /**
     * @param id       identifiant unique dans le domaine
     * @param nom      nom affiché
     * @param altitude altitude en mètres
     * @param acces    vrai si les usagers peuvent arriver sur le domaine par ce point
     */
    public Point(String id, String nom, int altitude, boolean acces) {
        this.id = id;
        this.nom = nom;
        this.altitude = altitude;
        this.acces = acces;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public int getAltitude() { return altitude; }
    public boolean estAcces() { return acces; }

    /** Position du point dans les tableaux du domaine (de 0 à n-1). */
    public int getIndex() { return index; }

    void setIndex(int index) { this.index = index; }

    @Override
    public String toString() { return nom + " (" + id + ")"; }
}
