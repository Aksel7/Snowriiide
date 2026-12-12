package snowride.modele;

// un sommet du graphe (haut/bas de piste, gare, jonction, entree du domaine...)
public class Point {
    private final String id;
    private final String nom;
    private final String type;      // juste pour l'affichage
    private final int altitude;
    private final boolean acces;    // vrai si on peut rentrer dans le domaine par la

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
