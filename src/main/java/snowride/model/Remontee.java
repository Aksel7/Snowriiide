package snowride.model;

/** Arc de montée : remontée mécanique. */
public class Remontee extends Segment {
    private final TypeRemontee type;
    private final int dureeTrajet;
    private final int attente;
    private final int capacite;

    /**
     * @param dureeTrajet durée du trajet en secondes
     * @param attente     attente moyenne au départ en secondes
     * @param capacite    capacité en skieurs par heure (évolution du besoin, rendu 3 section 6)
     */
    public Remontee(String id, String nom, Point origine, Point extremite, Etat etat,
                    TypeRemontee type, int dureeTrajet, int attente, int capacite) {
        super(id, nom, origine, extremite, etat);
        this.type = type;
        this.dureeTrajet = dureeTrajet;
        this.attente = attente;
        this.capacite = capacite;
    }

    public TypeRemontee getType() { return type; }

    /** @return capacité en skieurs par heure */
    public int getCapacite() { return capacite; }
    public int getDureeTrajet() { return dureeTrajet; }
    public int getAttente() { return attente; }

    /** Durée = trajet + attente moyenne. */
    @Override public int duree() { return dureeTrajet + attente; }
    @Override public int longueur() { return 0; }
    @Override public int nbRemontees() { return 1; }
    @Override public boolean estPiste() { return false; }
}
