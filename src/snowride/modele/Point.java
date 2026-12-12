package snowride.modele;

/**
 * Sommet du graphe : départ ou arrivée de piste ou de remontée, jonction, point d'accès.
 */
public class Point {
    private final String id;
    private final String nom;
    private final String type;
    private final int altitude;
    private final boolean acces;

    /**
     * @param id       identifiant unique (ex. "P1")
     * @param nom      nom affiché
     * @param type     type libre (STATION, JONCTION, SOMMET...)
     * @param altitude altitude en mètres
     * @param acces    vrai si c'est un point d'accès au domaine
     */
    public Point(String id, String nom, String type, int altitude, boolean acces) {
        this.id = id;
        this.nom = nom;
        this.type = type;
        this.altitude = altitude;
        this.acces = acces;
    }

    public String getId() { return id; }
    public String getNom() { return nom; }
    public String getType() { return type; }
    public int getAltitude() { return altitude; }
    public boolean estAcces() { return acces; }

    @Override
    public String toString() { return id + " (" + nom + ", " + altitude + " m)"; }
}
