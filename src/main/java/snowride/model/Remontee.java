package snowride.model;

/** Arc de montée : remontée mécanique. */
public class Remontee extends Segment {
    private final TypeRemontee type;
    private final int dureeTrajet;
    private final int attente;

    public Remontee(String id, String nom, Point origine, Point extremite, Etat etat,
                    TypeRemontee type, int dureeTrajet, int attente) {
        super(id, nom, origine, extremite, etat);
        this.type = type;
        this.dureeTrajet = dureeTrajet;
        this.attente = attente;
    }

    public TypeRemontee getType() { return type; }

    /** Durée = trajet + attente moyenne. */
    @Override public int duree() { return dureeTrajet + attente; }
    @Override public int longueur() { return 0; }
    @Override public int nbRemontees() { return 1; }
    @Override public boolean estPiste() { return false; }
}
